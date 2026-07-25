package com.wateedunexus.controller;

import com.wateedunexus.repository.StudentRepository;
import com.wateedunexus.security.StudentAccessGuard;
import com.wateedunexus.security.TenantContext;
import com.wateedunexus.service.ReportCardService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/report-cards")
public class ReportCardController {

    private final ReportCardService reportCardService;
    private final StudentAccessGuard accessGuard;
    private final StudentRepository studentRepository;

    public ReportCardController(ReportCardService reportCardService, StudentAccessGuard accessGuard,
                                StudentRepository studentRepository) {
        this.reportCardService = reportCardService;
        this.accessGuard = accessGuard;
        this.studentRepository = studentRepository;
    }

    @GetMapping("/{studentId}")
    public Map<String, Object> reportCard(@PathVariable Long studentId,
                                          @RequestParam(required = false) String term,
                                          Authentication auth) {
        accessGuard.requireAccess(auth, studentId);
        // Checked here, not just inside the (cached) service: a cache hit skips the service
        // method body entirely, so an ownership check there alone wouldn't run on every call.
        requireOwnedStudent(studentId);
        return reportCardService.buildWithRank(studentId, term);
    }

    private void requireOwnedStudent(Long studentId) {
        var student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        Long tenant = TenantContext.currentSchoolId();
        if (tenant == null || !tenant.equals(student.getSchoolId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found");
        }
    }

    /**
     * Class-wide report (all pupils in a class + class/subject averages and rankings).
     * Staff-only — restricted at the security layer (see SecurityConfig).
     */
    @GetMapping("/class")
    public Map<String, Object> classReport(@RequestParam String className,
                                           @RequestParam(required = false) String term) {
        return reportCardService.buildClass(className, term);
    }
}
