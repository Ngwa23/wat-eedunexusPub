package com.wateedunexus.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * One login/logout (or failed login) event — a SUPERADMIN-only security audit trail, not
 * tenant data. Deliberately global (no @TenantId): this is a platform-security concern the
 * platform owner needs visibility into across every school, not something a single school's
 * data isolation should apply to.
 *
 * User identity/role/school are denormalized (copied at the time of the event) rather than
 * joined live, so the audit trail stays accurate even if the account is later renamed, moved
 * to a different school, or deleted — the whole point of an audit log is what *was* true at
 * that moment, not what's true now. Append-only: there is no update or delete endpoint for it.
 */
@Entity
@Table(name = "login_audit")
@Getter
@Setter
public class LoginAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(nullable = false)
    private String userEmail;

    private String userFullName;

    @Enumerated(EnumType.STRING)
    private Role role;

    private Long schoolId;
    private String schoolName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuditAction action;

    private String ipAddress;

    /** Human-readable browser/OS parsed from the User-Agent, e.g. "Chrome on Windows". */
    private String device;

    @Column(columnDefinition = "text")
    private String userAgent;

    /**
     * "City, Country" resolved from ipAddress via a best-effort, non-blocking lookup (see
     * GeoLocationService) — null until that lookup completes (or fails/is skipped for a
     * private/local IP, in which case it's set to "Local Network").
     */
    private String location;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();
}
