package com.wateedunexus.controller;

import com.wateedunexus.dto.UserDtos.UserUpsertRequest;
import com.wateedunexus.dto.UserDtos.UserView;
import com.wateedunexus.model.Role;
import com.wateedunexus.model.User;
import com.wateedunexus.repository.ParentRepository;
import com.wateedunexus.repository.SchoolRepository;
import com.wateedunexus.repository.StudentRepository;
import com.wateedunexus.repository.UserRepository;
import com.wateedunexus.security.TenantContext;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Account administration (admin only): create, edit, assign roles, enable/disable, delete.
 *
 * Tenant-scoped: an ADMIN/MANAGER only ever sees/manages accounts in their own school. A
 * SUPERADMIN isn't tied to one school — they act within whichever school is currently selected
 * (X-School-Id header, resolved into {@link TenantContext} by JwtAuthFilter); with none
 * selected they get an unscoped, cross-school view (their own convenience, not a leak — every
 * OTHER role always has exactly one school). SUPERADMIN/ADMIN/MANAGER accounts themselves are
 * treated as tenant-agnostic here (see {@link #PROTECTED}), since they're platform/staff-level,
 * not tied to a single school's data.
 */
@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    /** Elevated accounts that only a SUPERADMIN may modify or delete. */
    private static final Set<Role> PROTECTED = EnumSet.of(Role.SUPERADMIN, Role.ADMIN, Role.MANAGER);

    private final UserRepository userRepository;
    private final SchoolRepository schoolRepository;
    private final PasswordEncoder passwordEncoder;
    private final StudentRepository studentRepository;
    private final ParentRepository parentRepository;

    public UserController(UserRepository userRepository, SchoolRepository schoolRepository,
                           PasswordEncoder passwordEncoder, StudentRepository studentRepository,
                           ParentRepository parentRepository) {
        this.userRepository = userRepository;
        this.schoolRepository = schoolRepository;
        this.passwordEncoder = passwordEncoder;
        this.studentRepository = studentRepository;
        this.parentRepository = parentRepository;
    }

    /**
     * STUDENT/PARENT accounts are linked to their own data purely by email match (see
     * StudentAccessGuard#ownedStudentIds) — an account whose email doesn't match any Student
     * (or, for PARENT, any Parent) record in this school would silently see nothing, which
     * looks like a bug rather than the mismatch it actually is. Catching it here, at account
     * creation, turns that silent footgun into a clear error instead: the login this account
     * uses must be the exact email already on that pupil's (or guardian's) own record, so the
     * name-to-account link the school relies on is always correct, not just assumed.
     */
    private void requireLinkedRecord(Role role, String email) {
        if (role == Role.STUDENT && studentRepository.findByEmailIgnoreCase(email).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No pupil record in this school has the email \"" + email + "\". " +
                    "Set that pupil's email (Students) to match before creating their login, " +
                    "or use the email already on their record.");
        }
        if (role == Role.PARENT && parentRepository.findByEmailIgnoreCase(email).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No parent/guardian record in this school has the email \"" + email + "\". " +
                    "Set that guardian's email (Parents) to match before creating their login, " +
                    "or use the email already on their record.");
        }
    }

    private boolean isSuperAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPERADMIN"));
    }

    private void requireSuperAdmin(Authentication auth, String action) {
        if (!isSuperAdmin(auth)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only a Super Admin can " + action + " Super Admin, Admin or Manager accounts.");
        }
    }

    /** The school the caller is currently acting within (their own, or the one a SUPERADMIN picked). */
    private Long currentTenant() {
        Long id = TenantContext.currentSchoolId();
        return (id == null || id.equals(0L)) ? null : id;
    }

    /**
     * Guards visibility/edits of one user against the caller's tenant: a SUPERADMIN target is
     * tenant-agnostic (touched regardless of the selected school); anyone else is only visible
     * when their school matches the caller's currently selected/own one. 404 (not 403) so a
     * cross-tenant id can't even be probed for existence.
     */
    private void requireTenantVisible(User target) {
        if (target.getRole() == Role.SUPERADMIN) return;
        Long tenant = currentTenant();
        if (tenant == null || !tenant.equals(target.getSchoolId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
    }

    @GetMapping
    public List<UserView> list(Authentication auth) {
        Long tenant = currentTenant();
        boolean callerIsSuperAdmin = isSuperAdmin(auth);
        return userRepository.findAll().stream()
                .filter(u -> {
                    // A SUPERADMIN caller with no school selected gets an unscoped, cross-school
                    // view (including fellow SUPERADMIN accounts); with one selected, that
                    // school's users plus SUPERADMIN accounts. A plain ADMIN/MANAGER never sees
                    // SUPERADMIN rows or another school's users — only their own school.
                    if (callerIsSuperAdmin) {
                        return tenant == null || u.getRole() == Role.SUPERADMIN || tenant.equals(u.getSchoolId());
                    }
                    return tenant != null && tenant.equals(u.getSchoolId());
                })
                .map(UserView::of)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserView create(@Valid @RequestBody UserUpsertRequest req, Authentication auth) {
        // Only a Super Admin can mint a Super Admin.
        if (req.role() == Role.SUPERADMIN && !isSuperAdmin(auth)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only a Super Admin can create Super Admin accounts.");
        }
        if (req.password() == null || req.password().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A password is required for a new user.");
        }
        if (req.password().length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must be at least 8 characters.");
        }
        if (userRepository.existsByEmailIgnoreCase(req.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email/username already exists.");
        }
        Role role = req.role() != null ? req.role() : Role.STUDENT;
        requireLinkedRecord(role, req.email());

        User u = new User();
        u.setFullName(req.fullName());
        u.setEmail(req.email());
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        u.setRole(role);
        u.setEnabled(req.enabled() == null || req.enabled());

        if (u.getRole() == Role.SUPERADMIN) {
            u.setSchoolId(null);
        } else {
            Long tenant = currentTenant();
            if (tenant == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Select a school first (X-School-Id header) before creating this account.");
            }
            u.setSchoolId(tenant);
        }
        return UserView.of(userRepository.save(u));
    }

    @PutMapping("/{id}")
    public UserView update(@PathVariable Long id, @Valid @RequestBody UserUpsertRequest req, Authentication auth) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        requireTenantVisible(u);

        // Elevated accounts (Super Admin / Admin / Manager) may only be modified by a Super Admin.
        if (PROTECTED.contains(u.getRole())) {
            requireSuperAdmin(auth, "modify");
        }
        // Only a Super Admin can grant the Super Admin role (prevents privilege escalation).
        if (req.role() == Role.SUPERADMIN && !isSuperAdmin(auth)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only a Super Admin can grant the Super Admin role.");
        }

        // If the email/username changed, ensure it's still unique
        if (!u.getEmail().equalsIgnoreCase(req.email()) && userRepository.existsByEmailIgnoreCase(req.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Another account already uses this email/username.");
        }
        u.setFullName(req.fullName());
        u.setEmail(req.email());
        if (req.role() != null) {
            // Moving a user to/from SUPERADMIN also flips their tenant (school-less <-> current school).
            if (req.role() == Role.SUPERADMIN) {
                u.setSchoolId(null);
            } else if (u.getRole() == Role.SUPERADMIN) {
                Long tenant = currentTenant();
                if (tenant == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Select a school first (X-School-Id header) before demoting a Super Admin.");
                }
                u.setSchoolId(tenant);
            }
            u.setRole(req.role());
        }
        if (req.enabled() != null) u.setEnabled(req.enabled());
        if (req.password() != null && !req.password().isBlank()) {
            if (req.password().length() < 8) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must be at least 8 characters.");
            }
            u.setPasswordHash(passwordEncoder.encode(req.password()));
        }
        requireLinkedRecord(u.getRole(), u.getEmail());
        return UserView.of(userRepository.save(u));
    }

    @PutMapping("/{id}/toggle")
    public UserView toggle(@PathVariable Long id, Authentication auth) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        requireTenantVisible(u);
        if (PROTECTED.contains(u.getRole())) {
            requireSuperAdmin(auth, "enable or disable");
        }
        u.setEnabled(!u.isEnabled());
        return UserView.of(userRepository.save(u));
    }

    /** Capability flags a SUPERADMIN may grant on top of a user's role. */
    private static final Set<String> GRANTABLE = Set.of("READ", "CREATE", "EDIT", "DELETE");

    /**
     * Grant/replace a user's extra capabilities (READ, CREATE, EDIT, DELETE) — the powers take
     * effect across the data modules on top of the user's role. READ is separate from (and
     * granted independently of) the others: it only unlocks viewing modules the user's role
     * can't otherwise see (see SecurityConfig's PERM_READ fallbacks on GET rules) — it does not
     * imply CREATE/EDIT/DELETE, same as those don't imply READ. SUPERADMIN only.
     * Body: {"permissions": ["CREATE","DELETE", ...]} (empty list clears all grants).
     */
    @PutMapping("/{id}/permissions")
    public UserView setPermissions(@PathVariable Long id, @RequestBody Map<String, Object> body, Authentication auth) {
        if (!isSuperAdmin(auth)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only a Super Admin can grant user capabilities.");
        }
        User u = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        requireTenantVisible(u);

        Object raw = body.get("permissions");
        String csv = "";
        if (raw instanceof Collection<?> col) {
            csv = col.stream().filter(Objects::nonNull)
                    .map(o -> o.toString().trim().toUpperCase())
                    .filter(GRANTABLE::contains)
                    .distinct()
                    .collect(Collectors.joining(","));
        }
        u.setPermissions(csv.isBlank() ? null : csv);
        return UserView.of(userRepository.save(u));
    }

    /**
     * Grant/replace the OTHER schools (beyond the user's own home school) this user may switch
     * into at login — see JwtAuthFilter#resolveTenant for how this is actually enforced.
     * SUPERADMIN only. Doesn't apply to SUPERADMIN targets (they already see every school).
     * Body: {"schoolIds": [3, 5]} (empty list clears all grants).
     */
    @PutMapping("/{id}/granted-schools")
    public UserView setGrantedSchools(@PathVariable Long id, @RequestBody Map<String, Object> body, Authentication auth) {
        if (!isSuperAdmin(auth)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only a Super Admin can grant school access.");
        }
        User u = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        requireTenantVisible(u);
        if (u.getRole() == Role.SUPERADMIN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A Super Admin already has access to every school.");
        }

        Object raw = body.get("schoolIds");
        String csv = "";
        if (raw instanceof Collection<?> col) {
            List<Long> ids = col.stream().filter(Objects::nonNull)
                    .map(o -> Long.valueOf(o.toString().trim()))
                    .filter(schoolRepository::existsById)
                    .filter(schoolId -> !schoolId.equals(u.getSchoolId())) // home school is implicit, not a "grant"
                    .distinct()
                    .toList();
            csv = ids.stream().map(String::valueOf).collect(Collectors.joining(","));
        }
        u.setGrantedSchoolIds(csv.isBlank() ? null : csv);
        return UserView.of(userRepository.save(u));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication auth) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        requireTenantVisible(u);
        if (PROTECTED.contains(u.getRole())) {
            requireSuperAdmin(auth, "delete");
        }
        userRepository.deleteById(id);
    }
}
