package com.wateedunexus.config;

import com.wateedunexus.model.*;
import com.wateedunexus.repository.*;
import com.wateedunexus.security.TenantContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Component
public class DataSeeder implements CommandLineRunner {

    /** Every fresh/migrated database has this school (created by V4__multi_tenancy.sql). */
    private static final String DEFAULT_SCHOOL_CODE = "DEFAULT";

    private final UserRepository users;
    private final SchoolRepository schools;
    private final StudentRepository students;
    private final TeacherRepository teachers;
    private final PersonnelRepository personnel;
    private final ParentRepository parents;
    private final SchoolClassRepository classes;
    private final SubjectRepository subjects;
    private final GradeRepository grades;
    private final FeeInvoiceRepository fees;
    private final FeeScheduleLineRepository feeScheduleLines;
    private final AnnouncementRepository announcements;
    private final PasswordEncoder encoder;
    private final SeedProperties seedProperties;

    @Value("${app.seed.admin-email}")
    private String adminEmail;
    @Value("${app.seed.admin-password}")
    private String adminPassword;

    // Optional super-admin seed. Only created when a super-admin email is configured
    // (SEED_SUPERADMIN_EMAIL); leave it blank to disable. A blank password means
    // "generate a random one and print it once", exactly like the admin seed.
    @Value("${app.seed.superadmin-email:}")
    private String superAdminEmail;
    @Value("${app.seed.superadmin-password:}")
    private String superAdminPassword;
    @Value("${app.seed.superadmin-name:Super Administrator}")
    private String superAdminName;

    public DataSeeder(UserRepository users, SchoolRepository schools, StudentRepository students,
                      TeacherRepository teachers, PersonnelRepository personnel, ParentRepository parents,
                      SchoolClassRepository classes, SubjectRepository subjects, GradeRepository grades,
                      FeeInvoiceRepository fees, FeeScheduleLineRepository feeScheduleLines,
                      AnnouncementRepository announcements, PasswordEncoder encoder,
                      SeedProperties seedProperties) {
        this.users = users;
        this.schools = schools;
        this.students = students;
        this.teachers = teachers;
        this.personnel = personnel;
        this.parents = parents;
        this.classes = classes;
        this.subjects = subjects;
        this.grades = grades;
        this.fees = fees;
        this.feeScheduleLines = feeScheduleLines;
        this.announcements = announcements;
        this.encoder = encoder;
        this.seedProperties = seedProperties;
    }

    @Override
    public void run(String... args) {
        // Every fresh/migrated database already has this school (see V4__multi_tenancy.sql).
        // Seeding runs on the startup thread (no HTTP request), so the tenant that Hibernate's
        // @TenantId auto-stamping uses has to be set here by hand, same as JwtAuthFilter does
        // per request — cleared afterwards so it can't leak into whichever thread serves the
        // first real request.
        School defaultSchool = schools.findByCodeIgnoreCase(DEFAULT_SCHOOL_CODE)
                .orElseThrow(() -> new IllegalStateException(
                        "Default school not found — V4__multi_tenancy.sql should have created it."));
        TenantContext.set(defaultSchool.getId());
        try {
            seedAdmin(defaultSchool);
            seedSuperAdmin();
            seedExtraSuperAdmins();
            if (students.count() == 0) {
                seedDemo();
            }
        } finally {
            TenantContext.clear();
        }
    }

    private void seedAdmin(School school) {
        if (!users.existsByEmailIgnoreCase(adminEmail)) {
            String password = (adminPassword == null || adminPassword.isBlank())
                    ? generateRandomPassword()
                    : adminPassword;
            User admin = new User();
            admin.setFullName("EEduNexus Administrator");
            admin.setEmail(adminEmail);
            admin.setPasswordHash(encoder.encode(password));
            admin.setRole(Role.ADMIN);
            admin.setSchoolId(school.getId());
            users.save(admin);
            System.out.println("========================================================");
            System.out.println(" Seeded ADMIN account:");
            System.out.println("   Email:    " + adminEmail);
            System.out.println("   Password: " + password);
            System.out.println(" This password will not be shown again — log in and change it,");
            System.out.println(" or set SEED_ADMIN_PASSWORD to control it explicitly next time.");
            System.out.println("========================================================");
        }
    }

    private void seedSuperAdmin() {
        // Opt-in: no super-admin email configured → nothing to seed.
        if (superAdminEmail == null || superAdminEmail.isBlank()) {
            return;
        }
        if (!users.existsByEmailIgnoreCase(superAdminEmail)) {
            String password = (superAdminPassword == null || superAdminPassword.isBlank())
                    ? generateRandomPassword()
                    : superAdminPassword;
            User superAdmin = new User();
            superAdmin.setFullName((superAdminName == null || superAdminName.isBlank())
                    ? "Super Administrator" : superAdminName);
            superAdmin.setEmail(superAdminEmail);
            superAdmin.setPasswordHash(encoder.encode(password));
            superAdmin.setRole(Role.SUPERADMIN);
            users.save(superAdmin);
            System.out.println("========================================================");
            System.out.println(" Seeded SUPERADMIN account:");
            System.out.println("   Name:     " + superAdmin.getFullName());
            System.out.println("   Email:    " + superAdminEmail);
            System.out.println("   Password: " + password);
            System.out.println(" This password will not be shown again — log in and change it,");
            System.out.println(" or set SEED_SUPERADMIN_PASSWORD to control it explicitly next time.");
            System.out.println("========================================================");
        }
    }

    /**
     * Additional super-admins provisioned during setup, seeded on first run so a
     * fresh database (e.g. after a volume reset) recreates them. Idempotent: each
     * is skipped if its email already exists. The primary super-admin is handled by
     * the env-driven {@link #seedSuperAdmin()} above.
     *
     * Entries come from configuration (app.seed.extra-superadmins), wired to the
     * SEED_SUPERADMIN2_ and SEED_SUPERADMIN3_ env vars, so no credentials live in
     * source: put the real values in the git-ignored .env or the k8s Secret. An
     * entry with a blank email is ignored; a blank password gets a random one that
     * is printed to the console once, exactly like the primary seeds.
     */
    private void seedExtraSuperAdmins() {
        for (SeedProperties.SuperAdmin sa : seedProperties.getExtraSuperadmins()) {
            if (sa.getEmail() == null || sa.getEmail().isBlank()) {
                continue;
            }
            String name = (sa.getName() == null || sa.getName().isBlank())
                    ? "Super Administrator" : sa.getName();
            createSuperAdminIfAbsent(name, sa.getEmail(), sa.getPassword());
        }
    }

    private void createSuperAdminIfAbsent(String fullName, String email, String rawPassword) {
        if (users.existsByEmailIgnoreCase(email)) {
            return;
        }
        String password = (rawPassword == null || rawPassword.isBlank())
                ? generateRandomPassword() : rawPassword;
        User superAdmin = new User();
        superAdmin.setFullName(fullName);
        superAdmin.setEmail(email);
        superAdmin.setPasswordHash(encoder.encode(password));
        superAdmin.setRole(Role.SUPERADMIN);
        users.save(superAdmin);
        System.out.println("========================================================");
        System.out.println(" Seeded SUPERADMIN account:");
        System.out.println("   Name:     " + fullName);
        System.out.println("   Email:    " + email);
        System.out.println("   Password: " + password);
        System.out.println(" This password will not be shown again — log in and change it,");
        System.out.println(" or set the matching SEED_SUPERADMINn_PASSWORD to control it.");
        System.out.println("========================================================");
    }

    private static String generateRandomPassword() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(16);
        for (int i = 0; i < 16; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private void seedDemo() {
        // Classes
        classes.saveAll(List.of(
                schoolClass("Grade 1", "A", "1", "Ms. Laura Bennett", "1-A"),
                schoolClass("Grade 5", "B", "5", "Mr. David Kunze", "5-B"),
                schoolClass("Grade 10", "A", "10", "Mrs. Sophie Ndongo", "10-A")
        ));

        // Subjects
        subjects.saveAll(List.of(
                subject("Mathematics", "MATH", 4),
                subject("English Language Arts", "ELA", 4),
                subject("Science", "SCI", 3),
                subject("Social Studies", "SOC", 2),
                subject("Physical Education", "PE", 1),
                subject("Citizenship Education", "CIT", 1),
                subject("Religious & Moral Education", "REL", 1),
                subject("Home Economics", "HEC", 2),
                subject("Environmental Studies", "ENV", 2)
        ));

        // Teachers
        teachers.saveAll(List.of(
                teacher("Laura Bennett", "l.bennett@victory.edu", "+237650000001", "Mathematics", "M.Ed"),
                teacher("David Kunze", "d.kunze@victory.edu", "+237650000002", "Science", "B.Sc"),
                teacher("Sophie Ndongo", "s.ndongo@victory.edu", "+237650000003", "English", "M.A")
        ));

        // Personnel
        personnel.saveAll(List.of(
                staff("Grace Mbella", "Registrar", "Administration"),
                staff("Peter Ade", "IT Support", "Technology"),
                staff("Marie Fotso", "School Nurse", "Health")
        ));

        // Parents + students
        Parent p1 = parents.save(parent("Robert Johnson", "r.johnson@example.com", "+237655111222", "Engineer"));
        Parent p2 = parents.save(parent("Amina Sow", "a.sow@example.com", "+237655333444", "Doctor"));

        Student s1 = students.save(student("Emily Johnson", "VEC-2026-001", "Grade 5", "B",
                LocalDate.of(2015, 3, 12), "Female", p1));
        Student s2 = students.save(student("Daniel Sow", "VEC-2026-002", "Grade 10", "A",
                LocalDate.of(2010, 7, 28), "Male", p2));

        // Grades for Emily (Term 1)
        grades.saveAll(List.of(
                grade(s1, "Mathematics", 4, "Term 1", 92, "A", "Excellent problem solving"),
                grade(s1, "English Language Arts", 4, "Term 1", 85, "B", "Strong reader"),
                grade(s1, "Science", 3, "Term 1", 88, "B", "Curious and engaged"),
                grade(s1, "Social Studies", 2, "Term 1", 90, "A", "Great participation")
        ));
        grades.saveAll(List.of(
                grade(s2, "Mathematics", 4, "Term 1", 78, "C", "Improving steadily"),
                grade(s2, "English Language Arts", 4, "Term 1", 82, "B", "Good essays"),
                grade(s2, "Science", 3, "Term 1", 91, "A", "Top of class")
        ));

        // Fees — provision the standard annual schedule (Registration + 3 terms) per student,
        // with illustrative per-line payments so the statement/invoice shows real balances.
        //   Emily: registration + Term 1 fully paid, Term 2 part-paid (200/800), Term 3 unpaid → owes 1,100
        seedFeeSchedule(s1, Map.of("Registration", 300.0, "Term 1", 1200.0, "Term 2", 200.0, "Term 3", 0.0));
        //   Daniel: registration paid, all tuition still outstanding → owes 2,500
        seedFeeSchedule(s2, Map.of("Registration", 300.0, "Term 1", 0.0, "Term 2", 0.0, "Term 3", 0.0));

        // Announcement
        Announcement a = new Announcement();
        a.setTitle("Welcome to the 2025/2026 Academic Year");
        a.setBody("EEduNexus Center welcomes all pupils, parents and staff to a new year of excellence. "
                + "Classes resume Monday. Please complete registration and fee payment through the parent portal.");
        a.setAudience("ALL");
        a.setAuthor("Administration");
        announcements.save(a);
    }

    // ---- helpers ----
    private SchoolClass schoolClass(String name, String section, String grade, String teacher, String room) {
        SchoolClass c = new SchoolClass();
        c.setName(name); c.setSection(section); c.setGradeLevel(grade);
        c.setHomeroomTeacher(teacher); c.setRoom(room); c.setCapacity(30);
        return c;
    }

    private Subject subject(String name, String code, int coeff) {
        Subject s = new Subject();
        s.setName(name); s.setCode(code); s.setCoefficient(coeff);
        return s;
    }

    private Teacher teacher(String name, String email, String phone, String specialty, String qual) {
        Teacher t = new Teacher();
        t.setFullName(name); t.setEmail(email); t.setPhone(phone);
        t.setSubjectSpecialty(specialty); t.setQualification(qual);
        t.setStaffNo("TCH-" + Math.abs(name.hashCode() % 10000));
        return t;
    }

    private Personnel staff(String name, String title, String dept) {
        Personnel p = new Personnel();
        p.setFullName(name); p.setJobTitle(title); p.setDepartment(dept);
        p.setStaffNo("STF-" + Math.abs(name.hashCode() % 10000));
        return p;
    }

    private Parent parent(String name, String email, String phone, String occupation) {
        Parent p = new Parent();
        p.setFullName(name); p.setEmail(email); p.setPhone(phone);
        p.setOccupation(occupation); p.setRelationship("Guardian");
        return p;
    }

    private Student student(String name, String admissionNo, String className, String section,
                            LocalDate dob, String gender, Parent guardian) {
        Student s = new Student();
        s.setFullName(name); s.setAdmissionNo(admissionNo); s.setClassName(className);
        s.setDateOfBirth(dob); s.setGender(gender);
        s.setGuardianName(guardian.getFullName()); s.setGuardianPhone(guardian.getPhone());
        s.setGuardianId(guardian.getId()); s.setNationality("Cameroonian");
        return s;
    }

    private Grade grade(Student s, String subject, int coeff, String term, double score, String letter, String remark) {
        Grade g = new Grade();
        g.setStudentId(s.getId()); g.setStudentName(s.getFullName()); g.setClassName(s.getClassName());
        g.setSubjectName(subject); g.setCoefficient(coeff); g.setTerm(term); g.setAcademicYear("2025/2026");
        g.setScore(score); g.setMaxScore(100.0); g.setLetterGrade(letter); g.setRemark(remark);
        return g;
    }

    /**
     * Seed the student's fee rows from the (now DB-backed, per-school) fee schedule — see
     * V14__fee_schedule_lines.sql, which backfills the default school with the same starter
     * lines this once read from the static FeeSchedule config — applying the given per-term
     * payments.
     */
    private void seedFeeSchedule(Student s, Map<String, Double> paidByTerm) {
        for (FeeScheduleLine l : feeScheduleLines.findAllByOrderBySortOrderAscIdAsc()) {
            double amount = l.getAmount() == null ? 0.0 : l.getAmount();
            double paid = paidByTerm.getOrDefault(l.getTerm(), 0.0);
            FeeInvoice f = new FeeInvoice();
            f.setStudentId(s.getId()); f.setStudentName(s.getFullName()); f.setClassName(s.getClassName());
            f.setDescription(l.getLabel()); f.setTerm(l.getTerm()); f.setAcademicYear(l.getAcademicYear());
            f.setAmount(amount); f.setAmountPaid(paid);
            f.setStatus(paid <= 0 ? "UNPAID" : paid < amount ? "PARTIAL" : "PAID");
            f.setDueDate(LocalDate.now().plusDays(30));
            if (paid >= amount) f.setPaidDate(LocalDate.now());
            fees.save(f);
        }
    }
}
