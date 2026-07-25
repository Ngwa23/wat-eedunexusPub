package com.wateedunexus.controller;

import com.wateedunexus.dto.SchoolDtos.*;
import com.wateedunexus.model.Role;
import com.wateedunexus.model.School;
import com.wateedunexus.model.User;
import com.wateedunexus.model.SchoolLevel;
import com.wateedunexus.repository.SchoolRepository;
import com.wateedunexus.repository.UserRepository;
import com.wateedunexus.security.TenantContext;
import com.wateedunexus.service.FeeScheduleSeedService;
import com.wateedunexus.service.SchoolCurriculumService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Tenant (school) administration — SUPERADMIN only. This is how new schools are onboarded. */
@RestController
@RequestMapping("/api/schools")
@PreAuthorize("hasRole('SUPERADMIN')")
public class SchoolController {

    /**
     * Curated {primary, secondary} color pairs auto-assigned to a school at creation (unless
     * the request already specifies its own — see {@link #pickUnusedColorPair()}), so schools
     * don't all default to the same navy/gold and every document is visually distinct
     * school-to-school out of the box. SUPERADMIN can still override either color per school
     * afterwards (see #update / the dashboard's color pickers).
     */
    private static final String[][] COLOR_PALETTE = {
            {"#1e3a8a", "#d4a537"}, // navy & gold
            {"#7c2d12", "#f2d98a"}, // burgundy & champagne
            {"#166534", "#fbbf24"}, // forest & amber
            {"#6d28d9", "#fde68a"}, // violet & pale gold
            {"#9f1239", "#fcd34d"}, // crimson & gold
            {"#0f766e", "#fed7aa"}, // teal & peach
            {"#4338ca", "#fca5a5"}, // indigo & rose
            {"#1e40af", "#fdba74"}, // slate blue & copper
            {"#065f46", "#fde047"}, // emerald & yellow
            {"#86198f", "#fbcfe8"}, // plum & pink
            {"#78350f", "#fed7aa"}, // umber & peach
            {"#164e63", "#a5f3fc"}, // deep cyan & sky
    };

    private final SchoolRepository schoolRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbc;
    private final SchoolCurriculumService curriculumService;
    private final FeeScheduleSeedService feeScheduleSeedService;

    public SchoolController(SchoolRepository schoolRepository, UserRepository userRepository,
                            PasswordEncoder passwordEncoder, JdbcTemplate jdbc,
                            SchoolCurriculumService curriculumService,
                            FeeScheduleSeedService feeScheduleSeedService) {
        this.schoolRepository = schoolRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jdbc = jdbc;
        this.curriculumService = curriculumService;
        this.feeScheduleSeedService = feeScheduleSeedService;
    }

    @GetMapping
    public List<School> list() {
        return schoolRepository.findAll();
    }

    /**
     * Branding for the caller's own school (name, address, contact, logo) — every printable
     * document (invoices, ID cards, report cards, ...) reads this to show the right school's
     * identity. Open to any authenticated role, not just SUPERADMIN: it's what a school's own
     * ADMIN/TEACHER/etc. use to render their documents, scoped by their normal tenant context
     * (their own school; for a SUPERADMIN, whichever school they've currently selected).
     */
    @GetMapping("/current")
    @PreAuthorize("isAuthenticated()")
    public School current() {
        Long tenant = TenantContext.currentSchoolId();
        if (tenant == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No school selected.");
        }
        return schoolRepository.findById(tenant)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "School not found"));
    }

    /**
     * Soft-deleted schools (schools themselves aren't tenant-owned data, so this is a
     * dedicated recycle bin here rather than going through /api/trash, whose queries are all
     * scoped to a selected tenant). Declared before /{id} so it isn't captured as a path
     * variable — same as /current above.
     */
    @GetMapping("/deleted")
    public List<Map<String, Object>> deleted() {
        return jdbc.query("SELECT id, code, name FROM schools WHERE deleted = true ORDER BY id DESC",
                (rs, i) -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getLong("id"));
                    row.put("code", rs.getString("code"));
                    row.put("name", rs.getString("name"));
                    return row;
                });
    }

    @GetMapping("/{id}")
    public School get(@PathVariable Long id) {
        return schoolRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "School not found"));
    }

    /**
     * Create a school and, if adminEmail is set, seed that school's first ADMIN account in the
     * same call — a school with no way to log in is otherwise useless. Leave adminEmail blank
     * to create the school only (an account can be added afterwards via /api/users).
     */
    /**
     * The first palette pair no currently-active school is using, so a new school never looks
     * identical to an existing one at a glance; once every pair is taken, cycles back around by
     * total school count (a collision only becomes possible past COLOR_PALETTE.length schools).
     */
    private String[] pickUnusedColorPair() {
        Set<String> usedPrimaries = schoolRepository.findAll().stream()
                .map(School::getPrimaryColor).collect(Collectors.toSet());
        for (String[] pair : COLOR_PALETTE) {
            if (!usedPrimaries.contains(pair[0])) return pair;
        }
        long count = schoolRepository.count();
        return COLOR_PALETTE[(int) (count % COLOR_PALETTE.length)];
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public School create(@Valid @RequestBody SchoolCreateRequest req) {
        String code = req.code().trim().toUpperCase();
        if (code.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "code is required.");
        }
        if (schoolRepository.existsByCodeIgnoreCase(code)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A school with this code already exists.");
        }

        SchoolLevel level = req.level() != null ? req.level() : SchoolLevel.PRIMARY;

        School school = new School();
        school.setCode(code);
        school.setName(req.name());
        school.setAddress(req.address());
        school.setPhone(req.phone());
        school.setEmail(req.email());
        school.setMotto(req.motto());
        school.setLogoBase64(req.logoBase64());
        if (req.documentTheme() != null) school.setDocumentTheme(req.documentTheme());
        school.setLevel(level);
        if (req.currency() != null) school.setCurrency(req.currency());
        if (req.primaryColor() != null && req.secondaryColor() != null) {
            school.setPrimaryColor(req.primaryColor());
            school.setSecondaryColor(req.secondaryColor());
        } else {
            String[] pair = pickUnusedColorPair();
            school.setPrimaryColor(pair[0]);
            school.setSecondaryColor(pair[1]);
        }
        school = schoolRepository.save(school);

        // Give the school a head start matching its level's Cameroon curriculum (classes +
        // subjects) — a starting point the school's own admin can edit freely afterwards.
        curriculumService.seed(school.getId(), level);

        // Same head-start treatment for its fee schedule (Registration + Term 1/2/3 defaults).
        feeScheduleSeedService.seed(school.getId());

        if (req.adminEmail() != null && !req.adminEmail().isBlank()) {
            if (userRepository.existsByEmailIgnoreCase(req.adminEmail())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
            }
            if (req.adminPassword() == null || req.adminPassword().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "adminPassword is required when adminEmail is set.");
            }
            User admin = new User();
            admin.setFullName(req.adminName() == null || req.adminName().isBlank() ? "Administrator" : req.adminName());
            admin.setEmail(req.adminEmail());
            admin.setPasswordHash(passwordEncoder.encode(req.adminPassword()));
            admin.setRole(Role.ADMIN);
            admin.setSchoolId(school.getId());
            userRepository.save(admin);
        }
        return school;
    }

    /**
     * Clones {@code id}'s branding + structure (classes, subjects, fee schedule) into a brand
     * new school under {@code code}. See {@link SchoolDuplicateRequest} — no people/activity
     * data is copied, only the setup.
     */
    @PostMapping("/{id}/duplicate")
    @ResponseStatus(HttpStatus.CREATED)
    public School duplicate(@PathVariable Long id, @Valid @RequestBody SchoolDuplicateRequest req) {
        School source = schoolRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "School not found"));
        String code = req.code().trim().toUpperCase();
        if (code.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "code is required.");
        }
        if (schoolRepository.existsByCodeIgnoreCase(code)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A school with this code already exists.");
        }

        School copy = new School();
        copy.setCode(code);
        copy.setName(req.name() != null && !req.name().isBlank() ? req.name() : source.getName() + " (Copy)");
        copy.setAddress(source.getAddress());
        copy.setPhone(source.getPhone());
        copy.setEmail(source.getEmail());
        copy.setMotto(source.getMotto());
        copy.setLogoBase64(source.getLogoBase64());
        copy.setDocumentTheme(source.getDocumentTheme());
        copy.setLevel(source.getLevel());
        copy.setCurrency(source.getCurrency());
        copy.setPrimaryColor(source.getPrimaryColor());
        copy.setSecondaryColor(source.getSecondaryColor());
        copy = schoolRepository.save(copy);

        curriculumService.duplicateFrom(source.getId(), copy.getId());
        feeScheduleSeedService.duplicateFrom(source.getId(), copy.getId());

        return copy;
    }

    @PutMapping("/{id}")
    public School update(@PathVariable Long id, @Valid @RequestBody SchoolUpdateRequest req) {
        School school = schoolRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "School not found"));
        school.setName(req.name());
        school.setAddress(req.address());
        school.setPhone(req.phone());
        school.setEmail(req.email());
        school.setMotto(req.motto());
        school.setLogoBase64(req.logoBase64());
        if (req.documentTheme() != null) school.setDocumentTheme(req.documentTheme());
        if (req.currency() != null) school.setCurrency(req.currency());
        if (req.primaryColor() != null) school.setPrimaryColor(req.primaryColor());
        if (req.secondaryColor() != null) school.setSecondaryColor(req.secondaryColor());
        if (req.active() != null) school.setActive(req.active());
        return schoolRepository.save(school);
    }

    /**
     * Soft-delete a school (its data is untouched and stays isolated exactly as before — this
     * only hides the school itself from the normal list/switcher, same as deleting any other
     * record in the app). Undo with {@link #restore}.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!schoolRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "School not found");
        }
        schoolRepository.deleteById(id);
    }

    /** Restore a soft-deleted school so it reappears in the school list/switcher. */
    @PostMapping("/{id}/restore")
    public School restore(@PathVariable Long id) {
        int n = jdbc.update("UPDATE schools SET deleted = false WHERE id = ? AND deleted = true", id);
        if (n == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No deleted school with that id.");
        return schoolRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "School not found"));
    }

    /** Permanently purge a soft-deleted school. This cannot be undone. */
    @DeleteMapping("/{id}/purge")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void purge(@PathVariable Long id) {
        int n = jdbc.update("DELETE FROM schools WHERE id = ? AND deleted = true", id);
        if (n == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No deleted school with that id.");
    }
}
