package com.wateedunexus.service;

import com.wateedunexus.config.CacheNames;
import com.wateedunexus.model.Grade;
import com.wateedunexus.model.Student;
import com.wateedunexus.repository.GradeRepository;
import com.wateedunexus.repository.StudentRepository;
import com.wateedunexus.security.TenantContext;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportCardService {

    private final StudentRepository studentRepository;
    private final GradeRepository gradeRepository;

    public ReportCardService(StudentRepository studentRepository, GradeRepository gradeRepository) {
        this.studentRepository = studentRepository;
        this.gradeRepository = gradeRepository;
    }

    /**
     * Access control must be enforced by the caller before invoking this method:
     * caching happens at the proxy boundary, so a check performed inside a
     * {@code @Cacheable} method would be skipped entirely on a cache hit.
     */
    @Cacheable(cacheNames = CacheNames.REPORT_CARDS, key = "#studentId + '-' + (#term == null ? 'all' : #term)")
    public Map<String, Object> build(Long studentId, String term) {
        // findById alone doesn't enforce tenant isolation (verified by hand — see
        // AbstractCrudController), so the schoolId check below is required, not optional:
        // without it, staff from any school could pull any other school's report card by id.
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        Long tenant = TenantContext.currentSchoolId();
        if (tenant == null || !tenant.equals(student.getSchoolId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found");
        }

        List<Grade> grades = (term != null && !term.isBlank())
                ? gradeRepository.findByStudentIdAndTerm(studentId, term)
                : gradeRepository.findByStudentId(studentId);

        double weightedSum = 0;
        double coeffSum = 0;
        for (Grade g : grades) {
            int coeff = g.getCoefficient() == null ? 1 : g.getCoefficient();
            double score = g.getScore() == null ? 0 : g.getScore();
            weightedSum += score * coeff;
            coeffSum += coeff;
        }
        double average = coeffSum > 0 ? Math.round((weightedSum / coeffSum) * 100.0) / 100.0 : 0;

        return Map.of(
                "student", student,
                "term", term == null ? "All Terms" : term,
                "grades", grades,
                "average", average,
                "totalCoefficient", coeffSum,
                "overallGrade", letterFor(average),
                "remark", remarkFor(average)
        );
    }

    /**
     * Class-wide report: each student's average (reusing {@link #build}), the class average
     * (mean of graded students' averages), per-subject class averages, pass rate, and rankings.
     * Access control (staff only) is enforced by the caller / security layer.
     */
    public Map<String, Object> buildClass(String className, String term) {
        List<Student> students = studentRepository.findByClassNameIgnoreCase(className);

        List<Map<String, Object>> rows = new ArrayList<>();
        // subject -> (studentId -> [scoreSum, count]) so each pupil's subject score can be ranked
        Map<String, Map<Long, double[]>> subjByStudent = new LinkedHashMap<>();
        Map<Long, String> nameById = new LinkedHashMap<>();
        final double passMark = 50.0;
        double avgSum = 0;
        int gradedCount = 0, passCount = 0;

        for (Student s : students) {
            Map<String, Object> r = build(s.getId(), term);
            @SuppressWarnings("unchecked")
            List<Grade> grades = (List<Grade>) r.get("grades");
            double average = ((Number) r.get("average")).doubleValue();
            boolean graded = grades != null && !grades.isEmpty();

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", s.getId());
            row.put("fullName", s.getFullName());
            row.put("admissionNo", s.getAdmissionNo());
            row.put("average", average);
            row.put("overallGrade", graded ? letterFor(average) : "—");
            row.put("remark", graded ? remarkFor(average) : "No grades");
            row.put("subjectCount", grades == null ? 0 : grades.size());
            row.put("graded", graded);
            rows.add(row);

            if (graded) {
                avgSum += average;
                gradedCount++;
                if (average >= passMark) passCount++;
                nameById.put(s.getId(), s.getFullName());
                for (Grade g : grades) {
                    double score = g.getScore() == null ? 0 : g.getScore();
                    String subj = g.getSubjectName() == null ? "—" : g.getSubjectName();
                    double[] agg = subjByStudent
                            .computeIfAbsent(subj, k -> new LinkedHashMap<>())
                            .computeIfAbsent(s.getId(), k -> new double[2]);
                    agg[0] += score; // aggregate across periods (e.g. annual = mean of the terms)
                    agg[1] += 1;
                }
            }
        }

        // Rank graded students by average (desc); ungraded students go last with no rank.
        List<Map<String, Object>> graded = rows.stream()
                .filter(r -> Boolean.TRUE.equals(r.get("graded")))
                .sorted((a, b) -> Double.compare((double) b.get("average"), (double) a.get("average")))
                .collect(Collectors.toList());
        for (int i = 0; i < graded.size(); i++) graded.get(i).put("rank", i + 1);
        List<Map<String, Object>> ordered = new ArrayList<>(graded);
        rows.stream().filter(r -> !Boolean.TRUE.equals(r.get("graded")))
                .forEach(r -> { r.put("rank", null); ordered.add(r); });

        double classAverage = gradedCount > 0 ? Math.round((avgSum / gradedCount) * 100.0) / 100.0 : 0;

        // Per subject: rank the pupils by their score (best first) and pick the subject champion.
        List<Map<String, Object>> subjectAverages = new ArrayList<>();
        for (Map.Entry<String, Map<Long, double[]>> e : subjByStudent.entrySet()) {
            List<Map<String, Object>> entries = new ArrayList<>();
            double sum = 0;
            for (Map.Entry<Long, double[]> se : e.getValue().entrySet()) {
                double[] agg = se.getValue();
                double sc = agg[1] > 0 ? Math.round((agg[0] / agg[1]) * 100.0) / 100.0 : 0;
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("studentId", se.getKey());
                m.put("name", nameById.get(se.getKey()));
                m.put("score", sc);
                entries.add(m);
                sum += sc;
            }
            entries.sort((a, b) -> Double.compare((double) b.get("score"), (double) a.get("score")));
            for (int i = 0; i < entries.size(); i++) entries.get(i).put("rank", i + 1);
            double subAvg = entries.isEmpty() ? 0 : Math.round((sum / entries.size()) * 100.0) / 100.0;
            Map<String, Object> sm = new LinkedHashMap<>();
            sm.put("subject", e.getKey());
            sm.put("average", subAvg);
            sm.put("grade", letterFor(subAvg));
            sm.put("count", entries.size());
            sm.put("leader", entries.isEmpty() ? null : Map.of("name", entries.get(0).get("name"), "score", entries.get(0).get("score")));
            sm.put("students", entries);
            subjectAverages.add(sm);
        }
        subjectAverages.sort((a, b) -> Double.compare((double) b.get("average"), (double) a.get("average")));

        Map<String, Object> highest = null, lowest = null;
        if (!graded.isEmpty()) {
            Map<String, Object> hi = graded.get(0), lo = graded.get(graded.size() - 1);
            highest = Map.of("fullName", hi.get("fullName"), "average", hi.get("average"));
            lowest = Map.of("fullName", lo.get("fullName"), "average", lo.get("average"));
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("className", className);
        out.put("term", term == null || term.isBlank() ? "All Terms" : term);
        long repeaterCount = students.stream().filter(Student::isRepeater).count();

        out.put("studentCount", students.size());
        out.put("gradedCount", gradedCount);
        out.put("repeaterCount", repeaterCount);
        out.put("classAverage", classAverage);
        out.put("classGrade", gradedCount > 0 ? letterFor(classAverage) : "—");
        out.put("passMark", passMark);
        out.put("passCount", passCount);
        out.put("passRate", gradedCount > 0 ? Math.round((passCount * 1000.0 / gradedCount)) / 10.0 : 0);
        out.put("highest", highest);
        out.put("lowest", lowest);
        out.put("subjectAverages", subjectAverages);
        out.put("students", ordered);
        return out;
    }

    /**
     * Single report card enriched with the pupil's standing in their class — overall position
     * (by weighted average) plus their rank in each individual subject. Reuses {@link #buildClass}
     * so the numbers match the class report exactly. Used by the individual report-card view.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> buildWithRank(Long studentId, String term) {
        Map<String, Object> base = build(studentId, term);
        Map<String, Object> out = new LinkedHashMap<>(base);
        Student student = (Student) base.get("student");

        Integer rank = null;
        int classSize = 0;
        int examRegistered = 0, examWrote = 0, repeaterCount = 0;
        Map<String, Object> subjectRanks = new LinkedHashMap<>();
        String className = student.getClassName();
        if (className != null && !className.isBlank()) {
            Map<String, Object> cls = buildClass(className, term);
            classSize = ((Number) cls.get("gradedCount")).intValue();
            // "Registered" = every pupil enrolled in the class; "wrote" = those with at least
            // one grade recorded this term; repeaters are counted regardless of grading status.
            examRegistered = ((Number) cls.get("studentCount")).intValue();
            examWrote = ((Number) cls.get("gradedCount")).intValue();
            repeaterCount = ((Number) cls.get("repeaterCount")).intValue();

            for (Map<String, Object> r : (List<Map<String, Object>>) cls.get("students")) {
                if (studentId.equals(((Number) r.get("id")).longValue())) { rank = (Integer) r.get("rank"); break; }
            }
            for (Map<String, Object> sub : (List<Map<String, Object>>) cls.get("subjectAverages")) {
                List<Map<String, Object>> sList = (List<Map<String, Object>>) sub.get("students");
                for (Map<String, Object> se : sList) {
                    if (studentId.equals(((Number) se.get("studentId")).longValue())) {
                        Map<String, Object> sr = new LinkedHashMap<>();
                        sr.put("rank", se.get("rank"));
                        sr.put("of", sList.size());
                        sr.put("score", se.get("score"));
                        subjectRanks.put((String) sub.get("subject"), sr);
                        break;
                    }
                }
            }
        }
        out.put("classRank", rank);
        out.put("classSize", classSize);
        out.put("subjectRanks", subjectRanks);
        out.put("examRegistered", examRegistered);
        out.put("examWrote", examWrote);
        out.put("repeaterCount", repeaterCount);
        out.put("isRepeater", student.isRepeater());
        return out;
    }

    private String letterFor(double avg) {
        if (avg >= 90) return "A";
        if (avg >= 80) return "B";
        if (avg >= 70) return "C";
        if (avg >= 60) return "D";
        return "F";
    }

    private String remarkFor(double avg) {
        if (avg >= 90) return "Outstanding";
        if (avg >= 80) return "Very Good";
        if (avg >= 70) return "Good";
        if (avg >= 60) return "Satisfactory";
        return "Needs Improvement";
    }
}
