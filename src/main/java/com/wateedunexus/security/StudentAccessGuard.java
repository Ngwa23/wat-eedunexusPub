package com.wateedunexus.security;

import com.wateedunexus.model.Parent;
import com.wateedunexus.model.Student;
import com.wateedunexus.repository.ParentRepository;
import com.wateedunexus.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.Set;

/**
 * Scopes student-linked data (student profiles, fees, report cards) to the
 * caller's own record for STUDENT/PARENT accounts. Staff roles are unrestricted.
 */
@Component
public class StudentAccessGuard {

    private static final Set<String> STAFF_ROLES =
            Set.of("ROLE_SUPERADMIN", "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_TEACHER", "ROLE_PERSONNEL");

    private final StudentRepository students;
    private final ParentRepository parents;

    public StudentAccessGuard(StudentRepository students, ParentRepository parents) {
        this.students = students;
        this.parents = parents;
    }

    public boolean isStaff(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(STAFF_ROLES::contains);
    }

    /** Student ids the caller may see: their own record (STUDENT) or their children's (PARENT). Empty if neither applies. */
    public Set<Long> ownedStudentIds(Authentication auth) {
        Set<Long> ids = new HashSet<>();
        if (auth == null) return ids;
        String email = auth.getName();

        students.findByEmailIgnoreCase(email).map(Student::getId).ifPresent(ids::add);

        parents.findByEmailIgnoreCase(email).map(Parent::getId).ifPresent(parentId ->
                students.findByGuardianId(parentId).forEach(s -> ids.add(s.getId())));

        return ids;
    }

    /** Throws 403/404 unless the caller is staff or the student id is one they own. */
    public void requireAccess(Authentication auth, Long studentId) {
        if (isStaff(auth)) return;
        if (!ownedStudentIds(auth).contains(studentId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found: " + studentId);
        }
    }
}
