package com.wateedunexus.controller;

import com.wateedunexus.config.CacheNames;
import com.wateedunexus.model.Student;
import com.wateedunexus.repository.StudentRepository;
import com.wateedunexus.security.StudentAccessGuard;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/students")
public class StudentController extends AbstractCrudController<Student> {

    private final StudentRepository studentRepository;
    private final StudentAccessGuard accessGuard;

    public StudentController(StudentRepository repository, StudentAccessGuard accessGuard) {
        super(repository);
        this.studentRepository = repository;
        this.accessGuard = accessGuard;
    }

    /** STUDENT/PARENT accounts only ever see their own (or their children's) record(s).
        condition=false opts this override out of AbstractCrudController#list()'s inherited
        @Cacheable, which is keyed only by entity class + tenant — Spring resolves cache metadata
        by method signature, so that annotation still applies here even though it isn't
        re-declared. Without this, the first caller's result (e.g. a SUPERADMIN's full roster)
        gets cached under "StudentController:&lt;schoolId&gt;" and served verbatim to every
        subsequent caller regardless of role — see FeeController#list() for the same fix, found
        and confirmed the same way (a STUDENT account briefly received every other student's data
        via the equivalent bug on /api/fees). */
    @Override
    @GetMapping
    @Cacheable(cacheNames = CacheNames.ENTITY_LISTS, condition = "false")
    public List<Student> list() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (accessGuard.isStaff(auth)) return studentRepository.findAll();
        Set<Long> owned = accessGuard.ownedStudentIds(auth);
        return studentRepository.findAllById(owned);
    }

    @Override
    @GetMapping("/{id}")
    public Student get(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        accessGuard.requireAccess(auth, id);
        // ownedOrThrow (not a raw findById): findById alone doesn't enforce tenant isolation
        // (verified by hand — see AbstractCrudController), so a staff account from another
        // school could otherwise still load this row past the ownership check above.
        return ownedOrThrow(id);
    }
}
