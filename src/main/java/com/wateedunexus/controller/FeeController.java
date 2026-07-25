package com.wateedunexus.controller;

import com.wateedunexus.config.CacheNames;
import com.wateedunexus.config.FeeSchedule;
import com.wateedunexus.model.FeeInvoice;
import com.wateedunexus.model.FeeScheduleLine;
import com.wateedunexus.model.Student;
import com.wateedunexus.repository.FeeInvoiceRepository;
import com.wateedunexus.repository.FeeScheduleLineRepository;
import com.wateedunexus.repository.StudentRepository;
import com.wateedunexus.security.StudentAccessGuard;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/fees")
public class FeeController extends AbstractCrudController<FeeInvoice> {

    private final FeeInvoiceRepository feeRepository;
    private final FeeScheduleLineRepository feeScheduleLineRepository;
    private final StudentRepository studentRepository;
    private final StudentAccessGuard accessGuard;

    public FeeController(FeeInvoiceRepository repository, FeeScheduleLineRepository feeScheduleLineRepository,
                         StudentRepository studentRepository, StudentAccessGuard accessGuard) {
        super(repository);
        this.feeRepository = repository;
        this.feeScheduleLineRepository = feeScheduleLineRepository;
        this.studentRepository = studentRepository;
        this.accessGuard = accessGuard;
    }

    /**
     * Loads a student by id and confirms it belongs to the caller's current tenant, or 404s.
     * Mirrors {@link AbstractCrudController#ownedOrThrow} for FeeInvoice's other id-based
     * lookups: plain findById does NOT enforce tenant isolation (verified by hand), so every
     * spot in this controller that resolves a raw studentId goes through this instead.
     */
    private Student requireOwnedStudent(Long studentId) {
        Student s = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        Long tenant = com.wateedunexus.security.TenantContext.currentSchoolId();
        if (tenant == null || !tenant.equals(s.getSchoolId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found");
        }
        return s;
    }

    /** STUDENT/PARENT accounts only ever see invoices for their own (or their children's) record(s).
        AbstractCrudController#list() is @Cacheable keyed only by entity class + tenant — fine for
        that generic case, but WRONG here: this override's result varies per caller (staff see
        everyone's invoices, a STUDENT/PARENT see only their own), and Spring resolves cache
        metadata by method signature, so the inherited annotation still applies to this override
        even though it isn't re-declared. Without condition=false, the first caller's result (e.g.
        a SUPERADMIN's full list) gets cached under "FeeController:&lt;schoolId&gt;" and is then
        served verbatim to every subsequent caller regardless of role — a real cross-account data
        leak, not a hypothetical one (verified live: a STUDENT account received every other
        student's fee invoices this way). See StudentController#list() for the same fix. */
    @Override
    @GetMapping
    @Cacheable(cacheNames = CacheNames.ENTITY_LISTS, condition = "false")
    public List<FeeInvoice> list() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (accessGuard.isStaff(auth)) return feeRepository.findAll();
        return feeRepository.findByStudentIdIn(accessGuard.ownedStudentIds(auth));
    }

    @Override
    @GetMapping("/{id}")
    public FeeInvoice get(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        FeeInvoice inv = ownedOrThrow(id);
        accessGuard.requireAccess(auth, inv.getStudentId());
        return inv;
    }

    @GetMapping("/student/{studentId}")
    public List<FeeInvoice> byStudent(@PathVariable Long studentId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        accessGuard.requireAccess(auth, studentId);
        requireOwnedStudent(studentId);
        return feeRepository.findByStudentId(studentId);
    }

    /** Record a payment against an invoice; updates amountPaid + status. Staff only (enforced in SecurityConfig). */
    @PostMapping("/{id}/pay")
    @CacheEvict(cacheNames = { CacheNames.ENTITY_LISTS, CacheNames.STATS, CacheNames.REPORT_CARDS }, allEntries = true)
    public FeeInvoice pay(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        FeeInvoice inv = ownedOrThrow(id);

        double payment = body.get("amount") == null ? 0 : Double.parseDouble(body.get("amount").toString());
        if (payment < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment amount cannot be negative.");
        }
        double alreadyPaid = inv.getAmountPaid() == null ? 0 : inv.getAmountPaid();
        double newPaid = alreadyPaid + payment;
        inv.setAmountPaid(newPaid);
        inv.setMethod(body.get("method") == null ? inv.getMethod() : body.get("method").toString());
        inv.setReference(body.get("reference") == null ? inv.getReference() : body.get("reference").toString());
        inv.setPaidDate(LocalDate.now());

        double total = inv.getAmount() == null ? 0 : inv.getAmount();
        if (newPaid <= 0) {
            inv.setStatus("UNPAID");
        } else if (newPaid < total) {
            inv.setStatus("PARTIAL");
        } else {
            inv.setStatus("PAID");
        }
        return feeRepository.save(inv);
    }

    /**
     * Buckets a student's class name into the fee-schedule group it's billed under. Classes
     * that don't match a known group (e.g. a secondary school's Forms) fall back to null, which
     * {@link #linesForGroup} treats as "use whatever school-wide lines exist" — the same
     * behaviour every school had before per-class-group schedules existed.
     */
    private static String classGroupFor(String className) {
        if (className == null) return null;
        String c = className.trim();
        if (c.startsWith("Class 6")) return "Class 6";
        if (c.startsWith("Class ")) return "Class 1-5";
        if (c.startsWith("Pre-Nursery")) return "Pre-Nursery";
        if (c.startsWith("Nursery 1")) return "Nursery 1";
        if (c.startsWith("Nursery 2")) return "Nursery 2";
        return null;
    }

    /**
     * Filters the school's full schedule down to the lines that apply to a given class group:
     * lines scoped to that exact group, plus any school-wide (classGroup == null) lines. When
     * the group itself is null (unmapped class, or no group requested), only the school-wide
     * lines apply — this keeps schools that never adopted per-class-group schedules unaffected.
     */
    private static List<FeeScheduleLine> linesForGroup(List<FeeScheduleLine> all, String group) {
        List<FeeScheduleLine> out = new ArrayList<>();
        for (FeeScheduleLine l : all) {
            if (l.getClassGroup() == null || l.getClassGroup().equals(group)) out.add(l);
        }
        return out;
    }

    /** The current tenant's fee schedule (SUPERADMIN-managed, see FeeScheduleController) + its
        totals. Pass classGroup to see just that group's lines (plus any school-wide ones);
        omit it to see the school's full schedule across every group. */
    @GetMapping("/schedule")
    public Map<String, Object> schedule(@RequestParam(required = false) String classGroup) {
        List<FeeScheduleLine> schedule = feeScheduleLineRepository.findAllByOrderBySortOrderAscIdAsc();
        if (classGroup != null) schedule = linesForGroup(schedule, classGroup);

        List<Map<String, Object>> lines = new ArrayList<>();
        double tuitionTotal = 0, registrationTotal = 0;
        String academicYear = null;
        for (FeeScheduleLine l : schedule) {
            double amount = l.getAmount() == null ? 0 : l.getAmount();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("label", l.getLabel());
            m.put("term", l.getTerm());
            m.put("amount", amount);
            m.put("category", l.getCategory());
            m.put("classGroup", l.getClassGroup());
            m.put("dueDate", l.getDueDate());
            lines.add(m);
            if ("TUITION".equals(l.getCategory())) tuitionTotal += amount; else registrationTotal += amount;
            if (academicYear == null && l.getAcademicYear() != null && !l.getAcademicYear().isBlank()) {
                academicYear = l.getAcademicYear();
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("academicYear", academicYear == null ? FeeSchedule.ACADEMIC_YEAR : academicYear);
        out.put("lines", lines);
        out.put("tuitionTotal", round2(tuitionTotal));
        out.put("registrationTotal", round2(registrationTotal));
        out.put("grandTotal", round2(tuitionTotal + registrationTotal));
        return out;
    }

    /**
     * Matches a fee row's term/description to a schedule line's term key ("Registration",
     * "Term 1", …), same normalisation the statement/provision logic below relies on so a
     * student's rows always bucket against the current schedule even if the row predates it.
     */
    private static String normaliseTerm(List<FeeScheduleLine> schedule, String term, String description) {
        String t = term == null ? "" : term.trim();
        for (FeeScheduleLine l : schedule) {
            if (l.getTerm() != null && l.getTerm().equalsIgnoreCase(t)) return l.getTerm();
        }
        String d = description == null ? "" : description.toLowerCase();
        if (d.contains("registration")) return "Registration";
        return t.isEmpty() ? "Other" : t;
    }

    /**
     * Annual statement of account for a student: every scheduled charge merged with the
     * student's actual fee rows, plus the per-line and overall balances. This is where the
     * fee math lives so the invoice and any report show identical numbers.
     */
    @GetMapping("/statement/{studentId}")
    public Map<String, Object> statement(@PathVariable Long studentId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        accessGuard.requireAccess(auth, studentId);
        Student student = requireOwnedStudent(studentId);

        List<FeeScheduleLine> schedule = linesForGroup(
                feeScheduleLineRepository.findAllByOrderBySortOrderAscIdAsc(),
                classGroupFor(student.getClassName()));
        List<FeeInvoice> rows = feeRepository.findByStudentId(studentId);

        // Aggregate a student's rows by schedule term (a term can span several rows/payments).
        Map<String, double[]> agg = new LinkedHashMap<>();   // term -> [charged, paid]
        Map<String, Long> firstInvoiceId = new LinkedHashMap<>();
        Map<String, String> labelByTerm = new LinkedHashMap<>();
        String studentName = student.getFullName(), className = student.getClassName();
        String academicYear = schedule.isEmpty() || schedule.get(0).getAcademicYear() == null
                ? FeeSchedule.ACADEMIC_YEAR : schedule.get(0).getAcademicYear();
        for (FeeInvoice r : rows) {
            String key = normaliseTerm(schedule, r.getTerm(), r.getDescription());
            double[] a = agg.computeIfAbsent(key, k -> new double[2]);
            a[0] += r.getAmount() == null ? 0 : r.getAmount();
            a[1] += r.getAmountPaid() == null ? 0 : r.getAmountPaid();
            firstInvoiceId.putIfAbsent(key, r.getId());
            labelByTerm.putIfAbsent(key, r.getDescription() == null || r.getDescription().isBlank() ? key : r.getDescription());
            if (r.getAcademicYear() != null && !r.getAcademicYear().isBlank()) academicYear = r.getAcademicYear();
        }

        List<Map<String, Object>> lines = new ArrayList<>();
        double tuitionCharged = 0, tuitionPaid = 0, regCharged = 0, regPaid = 0, totalDue = 0, totalPaid = 0;

        // 1) Every scheduled line always appears (charged even if no row exists yet → fully due).
        for (FeeScheduleLine l : schedule) {
            double scheduledAmount = l.getAmount() == null ? 0 : l.getAmount();
            double[] a = agg.remove(l.getTerm());
            double charged = a != null ? a[0] : scheduledAmount;
            double paid = a != null ? a[1] : 0.0;
            double due = Math.max(0, round2(charged - paid));
            lines.add(line(l.getLabel(), l.getTerm(), l.getCategory(), charged, paid, due, firstInvoiceId.get(l.getTerm()), l.getDueDate()));
            totalPaid += paid; totalDue += due;
            // An OTHER-category line folds into the non-tuition bucket alongside REGISTRATION.
            if ("TUITION".equals(l.getCategory())) { tuitionCharged += charged; tuitionPaid += paid; }
            else { regCharged += charged; regPaid += paid; }
        }
        // 2) Any extra, non-schedule fee rows are appended so nothing is hidden from the statement.
        for (Map.Entry<String, double[]> e : agg.entrySet()) {
            double charged = e.getValue()[0], paid = e.getValue()[1];
            double due = Math.max(0, round2(charged - paid));
            lines.add(line(labelByTerm.get(e.getKey()), e.getKey(), "OTHER", charged, paid, due, firstInvoiceId.get(e.getKey()), null));
            totalPaid += paid; totalDue += due;
            regCharged += charged; regPaid += paid;
        }

        double grandTotal = round2(regCharged + tuitionCharged);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("studentId", studentId);
        out.put("studentName", studentName);
        out.put("className", className);
        out.put("academicYear", academicYear);
        out.put("lines", lines);
        out.put("tuitionCharged", round2(tuitionCharged));
        out.put("tuitionPaid", round2(tuitionPaid));
        out.put("tuitionDue", round2(Math.max(0, tuitionCharged - tuitionPaid)));
        out.put("registrationCharged", round2(regCharged));
        out.put("registrationPaid", round2(regPaid));
        out.put("registrationDue", round2(Math.max(0, regCharged - regPaid)));
        out.put("grandTotal", round2(grandTotal));
        out.put("totalPaid", round2(totalPaid));
        out.put("balanceRemaining", round2(totalDue));
        out.put("status", totalDue <= 0 ? "PAID" : (totalPaid <= 0 ? "UNPAID" : "PARTIAL"));
        return out;
    }

    /**
     * Provision the current schedule for a student: creates any missing charge rows
     * (registration + the three terms, plus any extra fee lines) so per-line payments can be
     * recorded. Idempotent — a term the student already has is left untouched. Staff only
     * (SecurityConfig).
     */
    @PostMapping("/provision/{studentId}")
    @CacheEvict(cacheNames = { CacheNames.ENTITY_LISTS, CacheNames.STATS }, allEntries = true)
    public Map<String, Object> provision(@PathVariable Long studentId) {
        Student s = requireOwnedStudent(studentId);
        List<FeeScheduleLine> schedule = linesForGroup(
                feeScheduleLineRepository.findAllByOrderBySortOrderAscIdAsc(),
                classGroupFor(s.getClassName()));

        Set<String> existing = new java.util.HashSet<>();
        for (FeeInvoice r : feeRepository.findByStudentId(studentId)) {
            existing.add(normaliseTerm(schedule, r.getTerm(), r.getDescription()));
        }
        int created = 0;
        double grandTotal = 0;
        for (FeeScheduleLine l : schedule) {
            double amount = l.getAmount() == null ? 0 : l.getAmount();
            grandTotal += amount;
            if (existing.contains(l.getTerm())) continue;
            FeeInvoice inv = new FeeInvoice();
            inv.setStudentId(studentId);
            inv.setStudentName(s.getFullName());
            inv.setClassName(s.getClassName());
            inv.setDescription(l.getLabel());
            inv.setTerm(l.getTerm());
            inv.setAcademicYear(l.getAcademicYear());
            inv.setAmount(amount);
            inv.setAmountPaid(0.0);
            inv.setStatus("UNPAID");
            inv.setDueDate(l.getDueDate() != null ? l.getDueDate() : LocalDate.now().plusDays(30));
            feeRepository.save(inv);
            created++;
        }
        return Map.of("studentId", studentId, "created", created, "grandTotal", round2(grandTotal));
    }

    private static Map<String, Object> line(String label, String term, String category,
                                            double charged, double paid, double due, Long invoiceId,
                                            LocalDate dueDate) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("label", label);
        m.put("term", term);
        m.put("category", category);
        m.put("charged", round2(charged));
        m.put("paid", round2(paid));
        m.put("due", round2(due));
        m.put("status", due <= 0 && charged > 0 ? "PAID" : (paid <= 0 ? "UNPAID" : "PARTIAL"));
        m.put("invoiceId", invoiceId);
        m.put("dueDate", dueDate);
        return m;
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
