package com.wateedunexus.controller;

import com.wateedunexus.config.CacheNames;
import com.wateedunexus.security.TenantContext;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SUPERADMIN-only recycle bin. Every entity is soft-deleted (see @SQLDelete/@SQLRestriction),
 * so deleted rows stay in their tables but are hidden from all normal Hibernate queries. This
 * controller reaches them with native SQL (which bypasses the soft-delete filter) to list,
 * restore or permanently purge them.
 *
 * Native SQL also bypasses Hibernate's per-tenant @TenantId filter (that's a JPA/Hibernate-level
 * mechanism, not a database one), so every query here adds an explicit "school_id = ?" itself,
 * scoped to whichever school the SUPERADMIN currently has selected (X-School-Id header).
 *
 * Injection-safe: table names + display expressions come only from the fixed {@link #TYPES}
 * whitelist (never from the request); the record id and school id are always bound parameters.
 */
@RestController
@RequestMapping("/api/trash")
@PreAuthorize("hasRole('SUPERADMIN')")
public class TrashController {

    /** URL type key → (table, human label, SQL expression for a human-readable row label). */
    private record Meta(String table, String label, String display) {}

    private static final Map<String, Meta> TYPES = new LinkedHashMap<>();
    static {
        TYPES.put("students",      new Meta("students",       "Students",      "full_name"));
        TYPES.put("grades",        new Meta("grades",         "Grades",        "student_name || ' — ' || subject_name"));
        TYPES.put("fees",          new Meta("fee_invoices",   "Fee Invoices",  "student_name || ' — ' || description"));
        TYPES.put("subjects",      new Meta("subjects",       "Subjects",      "name"));
        TYPES.put("classes",       new Meta("school_classes", "Classes",       "name"));
        TYPES.put("teachers",      new Meta("teachers",       "Teachers",      "full_name"));
        TYPES.put("personnel",     new Meta("personnel",      "Personnel",     "full_name"));
        TYPES.put("parents",       new Meta("parents",        "Parents",       "full_name"));
        TYPES.put("expenses",      new Meta("expenses",       "Expenses",      "description"));
        TYPES.put("announcements", new Meta("announcements",  "Announcements", "title"));
        TYPES.put("appointments",  new Meta("appointments",   "Appointments",  "name"));
        TYPES.put("messages",      new Meta("messages",       "Messages",      "subject"));
        TYPES.put("attendance",    new Meta("attendance",     "Attendance",    "student_name"));
        TYPES.put("users",         new Meta("users",          "User Accounts", "full_name"));
        TYPES.put("fee-schedule-lines", new Meta("fee_schedule_lines", "Fee Schedule Lines", "label"));
        TYPES.put("academic-terms",     new Meta("academic_terms",     "Academic Terms",     "name"));
        TYPES.put("holidays",           new Meta("holidays",           "Holidays",           "name"));
    }

    private final JdbcTemplate jdbc;

    public TrashController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private Meta require(String type) {
        Meta m = TYPES.get(type);
        if (m == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown record type: " + type);
        return m;
    }

    /** The school the recycle bin operates within — a SUPERADMIN must pick one first. */
    private long requireTenant() {
        Long id = TenantContext.currentSchoolId();
        if (id == null || id.equals(0L)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Select a school first (X-School-Id header) to use the recycle bin.");
        }
        return id;
    }

    /** Count of deleted rows per type — powers the recycle-bin overview. */
    @GetMapping("/summary")
    public List<Map<String, Object>> summary() {
        long schoolId = requireTenant();
        List<Map<String, Object>> out = new ArrayList<>();
        int total = 0;
        for (Map.Entry<String, Meta> e : TYPES.entrySet()) {
            Integer n = jdbc.queryForObject(
                    "SELECT count(*) FROM " + e.getValue().table() + " WHERE deleted = true AND school_id = ?",
                    Integer.class, schoolId);
            int count = n == null ? 0 : n;
            total += count;
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("type", e.getKey());
            m.put("label", e.getValue().label());
            m.put("count", count);
            out.add(m);
        }
        Map<String, Object> t = new LinkedHashMap<>();
        t.put("type", "_total"); t.put("label", "Total"); t.put("count", total);
        out.add(t);
        return out;
    }

    /** The soft-deleted rows of one type (id + a human-readable label). */
    @GetMapping("/{type}")
    public List<Map<String, Object>> list(@PathVariable String type) {
        Meta m = require(type);
        long schoolId = requireTenant();
        return jdbc.query(
                "SELECT id, (" + m.display() + ") AS label FROM " + m.table()
                        + " WHERE deleted = true AND school_id = ? ORDER BY id DESC",
                (rs, i) -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getLong("id"));
                    row.put("label", rs.getString("label"));
                    return row;
                }, schoolId);
    }

    /** Restore a soft-deleted record so it reappears everywhere in the app. */
    @PostMapping("/{type}/{id}/restore")
    @CacheEvict(cacheNames = { CacheNames.ENTITY_LISTS, CacheNames.STATS, CacheNames.REPORT_CARDS }, allEntries = true)
    public Map<String, Object> restore(@PathVariable String type, @PathVariable Long id) {
        Meta m = require(type);
        long schoolId = requireTenant();
        int n = jdbc.update("UPDATE " + m.table() + " SET deleted = false WHERE id = ? AND deleted = true AND school_id = ?",
                id, schoolId);
        if (n == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No deleted record with that id.");
        return Map.of("restored", true, "type", type, "id", id);
    }

    /** Permanently purge a soft-deleted record. This cannot be undone. */
    @DeleteMapping("/{type}/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @CacheEvict(cacheNames = { CacheNames.ENTITY_LISTS, CacheNames.STATS, CacheNames.REPORT_CARDS }, allEntries = true)
    public void purge(@PathVariable String type, @PathVariable Long id) {
        Meta m = require(type);
        long schoolId = requireTenant();
        int n = jdbc.update("DELETE FROM " + m.table() + " WHERE id = ? AND deleted = true AND school_id = ?",
                id, schoolId);
        if (n == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No deleted record with that id.");
    }
}
