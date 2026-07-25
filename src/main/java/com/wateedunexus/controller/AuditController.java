package com.wateedunexus.controller;

import com.wateedunexus.model.LoginAudit;
import com.wateedunexus.repository.LoginAuditRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

/**
 * SUPERADMIN-only login/logout audit trail — who signed in or out (or failed to), when, from
 * what device/IP, and (best-effort) where from. Deliberately global across every school: this
 * is a platform security concern the platform owner needs to see everywhere, not tenant data
 * subject to the app's usual per-school isolation.
 */
@RestController
@RequestMapping("/api/audit")
@PreAuthorize("hasRole('SUPERADMIN')")
public class AuditController {

    private final LoginAuditRepository auditRepository;

    public AuditController(LoginAuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    /**
     * @param from     inclusive start date (yyyy-MM-dd); defaults to no lower bound
     * @param to       inclusive end date (yyyy-MM-dd); defaults to no upper bound
     * @param email    case-insensitive substring match against the account's email
     * @param schoolId restrict to one school (superadmin accounts have none, so they're never matched by this)
     * @param limit    max rows returned, newest first (default 200, capped at 1000)
     */
    @GetMapping("/logins")
    public List<LoginAudit> logins(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                   @RequestParam(required = false) String email,
                                   @RequestParam(required = false) Long schoolId,
                                   @RequestParam(required = false, defaultValue = "200") int limit) {
        Instant fromInstant = from == null ? null : from.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant toInstant = to == null ? null : to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        int cappedLimit = Math.max(1, Math.min(limit, 1000));
        return auditRepository.search(fromInstant, toInstant, blankToNull(email), schoolId, PageRequest.of(0, cappedLimit));
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
