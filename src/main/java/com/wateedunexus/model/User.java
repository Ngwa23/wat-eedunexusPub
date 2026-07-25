package com.wateedunexus.model;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "users")
@Getter
@Setter
// Soft delete: a delete flips `deleted` to true instead of removing the row, and every
// normal query is auto-filtered to deleted = false. The SUPERADMIN recycle bin reads/restores
// these rows via native SQL (which bypasses the filter). See TrashController.
@SQLDelete(sql = "UPDATE users SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class User implements Identifiable {

    /** Soft-delete flag (managed by @SQLDelete/@SQLRestriction). */
    private boolean deleted = false;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.STUDENT;

    /**
     * The school this account belongs to. Null only for SUPERADMIN (a platform-level account
     * not scoped to any one school). Unlike the data entities, this is NOT @TenantId: it needs
     * to stay nullable for that one role, so it's populated and checked by hand (see
     * UserController, TrashController, AuthService) rather than by Hibernate's auto-filter.
     */
    @Column(name = "school_id")
    private Long schoolId;

    private boolean enabled = true;

    /**
     * Extra capabilities a SUPERADMIN has granted this user ON TOP of their role — a CSV of
     * flags from {CREATE, EDIT, DELETE, REPRODUCE}. Surfaced as PERM_* authorities so the
     * security layer lets the user perform that action across the data modules regardless of
     * their base role. Null/blank = no extra grants.
     */
    @Column(length = 255)
    private String permissions;

    /**
     * Other schools (beyond {@link #schoolId}, their normal/home school) a SUPERADMIN has
     * granted this user visibility into — a CSV of school ids, e.g. "3,5,7". Lets a user who
     * legitimately works across schools (e.g. a shared accountant) switch between them at
     * login, without changing their home school or promoting them to SUPERADMIN. See
     * JwtAuthFilter#resolveTenant, which is what actually enforces this list server-side —
     * this column (and the JWT claim baked from it) is never trusted as authorization on its
     * own beyond "was this school in the list the SUPERADMIN set."
     */
    @Column(name = "granted_school_ids", length = 500)
    private String grantedSchoolIds;

    @Column(columnDefinition = "text")
    private String photoBase64;

    private Instant createdAt = Instant.now();

    /** The granted capability flags as a normalised, de-duplicated list (empty if none). */
    public java.util.List<String> grantedPermissions() {
        if (permissions == null || permissions.isBlank()) return java.util.List.of();
        return java.util.Arrays.stream(permissions.split(","))
                .map(String::trim).map(String::toUpperCase)
                .filter(s -> !s.isEmpty()).distinct().toList();
    }

    /** The extra schools granted to this user, as ids (empty if none). */
    public java.util.List<Long> grantedSchoolIdList() {
        if (grantedSchoolIds == null || grantedSchoolIds.isBlank()) return java.util.List.of();
        return java.util.Arrays.stream(grantedSchoolIds.split(","))
                .map(String::trim).filter(s -> !s.isEmpty())
                .map(Long::valueOf).distinct().toList();
    }
}
