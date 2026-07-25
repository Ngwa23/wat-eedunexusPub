package com.wateedunexus.service;

import com.wateedunexus.model.SchoolClass;
import com.wateedunexus.model.SchoolLevel;
import com.wateedunexus.model.Subject;
import com.wateedunexus.repository.SchoolClassRepository;
import com.wateedunexus.repository.SubjectRepository;
import com.wateedunexus.security.TenantContext;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Auto-seeds a new school's classes and subjects to match its chosen {@link SchoolLevel},
 * following the Cameroon (Anglophone subsystem) curriculum structure. A PRIMARY school gets the
 * full Pre-Nursery → Class 6 structure (Pre-Nursery, Nursery 1-2, Class 1-6) and both the
 * early-years and primary subject lists combined — matching how a typical Cameroonian "primary
 * school" is actually run as one institution spanning nursery through Class 6, not as separate
 * schools. PRE_NURSERY/NURSERY remain available as their own levels for a standalone
 * nursery/kindergarten that isn't attached to a primary section. A SECONDARY school gets Form
 * 1..5 + Lower/Upper Sixth and the O/A-Level subject list. This is a starting point, not a
 * lock-in: the school's own admin can add, edit or remove classes/subjects afterwards like any
 * other record.
 *
 * UNIVERSITY gets Level 100..500 as classes but no subjects — course offerings vary too much
 * by faculty/department to usefully guess, so those are left for the school to add itself.
 */
@Service
public class SchoolCurriculumService {

    private record SubjectSpec(String name, String code, int coefficient) {}

    private static final List<String> PRE_NURSERY_CLASSES = List.of("Pre-Nursery");
    private static final List<String> NURSERY_CLASSES = List.of("Nursery 1", "Nursery 2");
    /** Full primary structure — includes the nursery section, since a Cameroonian "primary
        school" is typically one institution spanning Pre-Nursery through Class 6. */
    private static final List<String> PRIMARY_CLASSES =
            List.of("Pre-Nursery", "Nursery 1", "Nursery 2",
                    "Class 1", "Class 2", "Class 3", "Class 4", "Class 5", "Class 6");
    private static final List<String> SECONDARY_CLASSES =
            List.of("Form 1", "Form 2", "Form 3", "Form 4", "Form 5", "Lower Sixth", "Upper Sixth");
    private static final List<String> UNIVERSITY_CLASSES =
            List.of("Level 100", "Level 200", "Level 300", "Level 400", "Level 500");

    private static final List<SubjectSpec> EARLY_YEARS_SUBJECTS = List.of(
            new SubjectSpec("Numeracy", "NUM", 2),
            new SubjectSpec("Literacy (English)", "LITE", 2),
            new SubjectSpec("Literacy (French)", "LITF", 2),
            new SubjectSpec("Creative Arts", "CART", 1),
            new SubjectSpec("Physical Development", "PD", 1),
            new SubjectSpec("Health & Hygiene", "HH", 1)
    );

    /** Class 1-6 subjects — combined with EARLY_YEARS_SUBJECTS below into PRIMARY_ALL_SUBJECTS,
        the full subject list a PRIMARY school is seeded with (its nursery section uses the
        early-years subjects, its Class 1-6 section uses these). */
    private static final List<SubjectSpec> PRIMARY_SUBJECTS = List.of(
            new SubjectSpec("Mathematics", "MATH", 4),
            new SubjectSpec("English Language Arts", "ELA", 4),
            new SubjectSpec("Science", "SCI", 3),
            new SubjectSpec("Social Studies", "SOC", 2),
            new SubjectSpec("French", "FRE", 2),
            new SubjectSpec("Physical Education", "PE", 1),
            new SubjectSpec("Citizenship Education", "CIT", 1),
            new SubjectSpec("Religious & Moral Education", "REL", 1),
            new SubjectSpec("Home Economics", "HEC", 2),
            new SubjectSpec("Environmental Studies", "ENV", 2),
            new SubjectSpec("Agriculture", "AGR", 1),
            new SubjectSpec("Fine Arts", "ART", 1),
            new SubjectSpec("Music", "MUS", 1),
            new SubjectSpec("Information & Communication Technology", "ICT", 2)
    );

    private static final List<SubjectSpec> PRIMARY_ALL_SUBJECTS =
            Stream.concat(EARLY_YEARS_SUBJECTS.stream(), PRIMARY_SUBJECTS.stream()).toList();

    private static final List<SubjectSpec> SECONDARY_SUBJECTS = List.of(
            new SubjectSpec("English Language", "ENG", 4),
            new SubjectSpec("Literature in English", "LIT", 2),
            new SubjectSpec("Mathematics", "MATH", 4),
            new SubjectSpec("Physics", "PHY", 3),
            new SubjectSpec("Chemistry", "CHE", 3),
            new SubjectSpec("Biology", "BIO", 3),
            new SubjectSpec("Geography", "GEO", 2),
            new SubjectSpec("History", "HIS", 2),
            new SubjectSpec("French", "FRE", 2),
            new SubjectSpec("Citizenship Education", "CIT", 1),
            new SubjectSpec("Religious & Moral Education", "REL", 1),
            new SubjectSpec("Computer Science", "ICT", 2),
            new SubjectSpec("Economics", "ECO", 2),
            new SubjectSpec("Physical Education", "PE", 1)
    );

    private static final Map<SchoolLevel, List<String>> CLASSES_BY_LEVEL = Map.of(
            SchoolLevel.PRE_NURSERY, PRE_NURSERY_CLASSES,
            SchoolLevel.NURSERY, NURSERY_CLASSES,
            SchoolLevel.PRIMARY, PRIMARY_CLASSES,
            SchoolLevel.SECONDARY, SECONDARY_CLASSES,
            SchoolLevel.UNIVERSITY, UNIVERSITY_CLASSES
    );

    private static final Map<SchoolLevel, List<SubjectSpec>> SUBJECTS_BY_LEVEL = Map.of(
            SchoolLevel.PRE_NURSERY, EARLY_YEARS_SUBJECTS,
            SchoolLevel.NURSERY, EARLY_YEARS_SUBJECTS,
            SchoolLevel.PRIMARY, PRIMARY_ALL_SUBJECTS,
            SchoolLevel.SECONDARY, SECONDARY_SUBJECTS,
            SchoolLevel.UNIVERSITY, List.of()
    );

    private final SchoolClassRepository classes;
    private final SubjectRepository subjects;

    public SchoolCurriculumService(SchoolClassRepository classes, SubjectRepository subjects) {
        this.classes = classes;
        this.subjects = subjects;
    }

    /**
     * Seeds classes/subjects for the given school. Runs within the caller's own request (a
     * SUPERADMIN creating the school), so it borrows {@link TenantContext} just long enough to
     * stamp the new rows with the right school_id (@TenantId auto-populates it from whatever
     * TenantContext currently holds), then restores whatever tenant the caller had before —
     * same pattern DataSeeder uses at startup, just scoped to one request instead of the whole
     * app's boot sequence.
     */
    public void seed(Long schoolId, SchoolLevel level) {
        Long previous = TenantContext.currentSchoolId();
        TenantContext.set(schoolId);
        try {
            for (String className : CLASSES_BY_LEVEL.getOrDefault(level, List.of())) {
                SchoolClass c = new SchoolClass();
                c.setName(className);
                c.setGradeLevel(className);
                c.setCapacity(30);
                classes.save(c);
            }
            for (SubjectSpec spec : SUBJECTS_BY_LEVEL.getOrDefault(level, List.of())) {
                Subject s = new Subject();
                s.setName(spec.name());
                s.setCode(spec.code());
                s.setCoefficient(spec.coefficient());
                subjects.save(s);
            }
        } finally {
            TenantContext.set(previous);
        }
    }

    /**
     * Clones every class and subject from one school into another — used by "duplicate school"
     * (see SchoolController#duplicate) to copy a school's structure regardless of whether it
     * still matches its original curriculum-level seed (the source may have been edited freely
     * since creation, same as {@link #seed} is only ever a starting point).
     */
    public void duplicateFrom(Long sourceSchoolId, Long targetSchoolId) {
        Long previous = TenantContext.currentSchoolId();
        TenantContext.set(sourceSchoolId);
        List<SchoolClass> sourceClasses = classes.findAll();
        List<Subject> sourceSubjects = subjects.findAll();
        TenantContext.set(previous);

        TenantContext.set(targetSchoolId);
        try {
            for (SchoolClass c : sourceClasses) {
                SchoolClass copy = new SchoolClass();
                copy.setName(c.getName());
                copy.setSection(c.getSection());
                copy.setGradeLevel(c.getGradeLevel());
                copy.setCapacity(c.getCapacity());
                copy.setRoom(c.getRoom());
                // homeroomTeacher intentionally left blank — a teacher name from the source
                // school isn't a real staff member of the new one.
                classes.save(copy);
            }
            for (Subject s : sourceSubjects) {
                Subject copy = new Subject();
                copy.setName(s.getName());
                copy.setCode(s.getCode());
                copy.setCoefficient(s.getCoefficient());
                copy.setClassGroup(s.getClassGroup());
                copy.setAssessmentMethod(s.getAssessmentMethod());
                subjects.save(copy);
            }
        } finally {
            TenantContext.set(previous);
        }
    }
}
