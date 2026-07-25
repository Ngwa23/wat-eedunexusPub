package com.wateedunexus.controller;

import com.wateedunexus.dto.PublicMessageRequest;
import com.wateedunexus.model.LandingMedia;
import com.wateedunexus.model.Message;
import com.wateedunexus.model.PlatformInquiry;
import com.wateedunexus.model.School;
import com.wateedunexus.model.PageContentOverride;
import com.wateedunexus.repository.LandingContentRepository;
import com.wateedunexus.repository.LandingMediaRepository;
import com.wateedunexus.repository.MessageRepository;
import com.wateedunexus.repository.PageContentOverrideRepository;
import com.wateedunexus.repository.PlatformInquiryRepository;
import com.wateedunexus.repository.SchoolRepository;
import com.wateedunexus.security.TenantContext;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Unauthenticated, cross-school endpoints for the public marketing site (see SecurityConfig:
 * /api/public/** is permitAll). Deliberately bypasses the normal per-tenant isolation: this is
 * the one place the app intentionally shows a slice of every school's data to any visitor, so
 * it only ever selects specifically non-sensitive, broadcast-by-design fields (an announcement
 * a school itself marked for its whole community) — never student, financial or account data.
 *
 * Uses raw JDBC for reads rather than the JPA repositories: Hibernate's @TenantId filter (see
 * TenantIdentifierResolver) would otherwise scope the query to a single tenant, or — with no
 * tenant resolvable for an anonymous visitor — return nothing at all.
 */
@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final JdbcTemplate jdbc;
    private final SchoolRepository schoolRepository;
    private final MessageRepository messageRepository;
    private final PlatformInquiryRepository platformInquiryRepository;
    private final LandingContentRepository landingContentRepository;
    private final LandingMediaRepository landingMediaRepository;
    private final PageContentOverrideRepository pageContentOverrideRepository;

    public PublicController(JdbcTemplate jdbc, SchoolRepository schoolRepository,
                            MessageRepository messageRepository,
                            PlatformInquiryRepository platformInquiryRepository,
                            LandingContentRepository landingContentRepository,
                            LandingMediaRepository landingMediaRepository,
                            PageContentOverrideRepository pageContentOverrideRepository) {
        this.jdbc = jdbc;
        this.schoolRepository = schoolRepository;
        this.messageRepository = messageRepository;
        this.platformInquiryRepository = platformInquiryRepository;
        this.landingContentRepository = landingContentRepository;
        this.landingMediaRepository = landingMediaRepository;
        this.pageContentOverrideRepository = pageContentOverrideRepository;
    }

    /** Recent ALL-audience announcements from every active school, newest first. */
    @GetMapping("/announcements")
    public List<Map<String, Object>> announcements() {
        return jdbc.query(
                "SELECT a.id, a.title, a.body, a.author, a.created_at, s.name AS school_name, s.code AS school_code " +
                "FROM announcements a JOIN schools s ON s.id = a.school_id " +
                "WHERE a.deleted = false AND s.deleted = false AND s.active = true AND a.audience = 'ALL' " +
                "ORDER BY a.created_at DESC LIMIT 30",
                (rs, i) -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getLong("id"));
                    row.put("title", rs.getString("title"));
                    row.put("body", rs.getString("body"));
                    row.put("author", rs.getString("author"));
                    row.put("createdAt", rs.getObject("created_at", OffsetDateTime.class));
                    row.put("schoolName", rs.getString("school_name"));
                    row.put("schoolCode", rs.getString("school_code"));
                    return row;
                });
    }

    /** Active schools (id/name/code only) — populates the "who is this for?" picker on the contact form. */
    @GetMapping("/schools")
    public List<Map<String, Object>> schools() {
        return jdbc.query(
                "SELECT id, name, code FROM schools WHERE deleted = false AND active = true ORDER BY name",
                (rs, i) -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getLong("id"));
                    row.put("name", rs.getString("name"));
                    row.put("code", rs.getString("code"));
                    return row;
                });
    }

    /**
     * A visitor's contact-form (or chat) submission. schoolId picks the target: set, it lands
     * in that school's own Message inbox (staff-visible, same as any other school data); left
     * null, it's a platform-level inquiry (demo request, "onboard my school", support) visible
     * only to SUPERADMIN.
     */
    @PostMapping("/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public void submitMessage(@Valid @RequestBody PublicMessageRequest req) {
        if (req.schoolId() != null) {
            School school = schoolRepository.findById(req.schoolId())
                    .filter(School::isActive)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown or inactive school."));

            // Message is @TenantId — stamp it by borrowing TenantContext just for this save,
            // same pattern SchoolCurriculumService uses to seed a brand-new school's data.
            Long previous = TenantContext.currentSchoolId();
            TenantContext.set(school.getId());
            try {
                Message m = new Message();
                m.setName(req.name());
                m.setEmail(req.email());
                m.setPhone(req.phone());
                m.setSubject(req.subject());
                m.setBody(req.body());
                m.setSource(req.source() == null || req.source().isBlank() ? "CONTACT" : req.source());
                messageRepository.save(m);
            } finally {
                TenantContext.set(previous);
            }
        } else {
            PlatformInquiry inq = new PlatformInquiry();
            inq.setName(req.name());
            inq.setEmail(req.email());
            inq.setPhone(req.phone());
            inq.setSubject(req.subject());
            inq.setBody(req.body());
            inq.setSource(req.source() == null || req.source().isBlank() ? "CONTACT" : req.source());
            platformInquiryRepository.save(inq);
        }
    }

    /**
     * The SUPERADMIN-editable site logo — see {@link com.wateedunexus.model.LandingContent}.
     * Plain JPA is fine here (unlike the raw JDBC used elsewhere in this controller): this
     * entity has no @TenantId, so there's no tenant filter to bypass. Always returns a value —
     * the row is inserted once by V16__landing_content.sql — falling back to null only if it's
     * ever missing.
     */
    @GetMapping("/content")
    public Map<String, Object> content() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("logoBase64", landingContentRepository.findById(1L).map(c -> c.getLogoBase64()).orElse(null));
        return out;
    }

    /**
     * Every SUPERADMIN content override currently in effect on the public site / login page —
     * see {@link PageContentOverride}. The frontend applies each by matching the key straight
     * back to the data-i18n (text) or data-editimg (image) element it came from.
     */
    @GetMapping("/page-content")
    public Map<String, String> pageContent() {
        Map<String, String> out = new LinkedHashMap<>();
        for (PageContentOverride o : pageContentOverrideRepository.findAll()) {
            out.put(o.getContentKey(), o.getContentValue());
        }
        return out;
    }

    /** The SUPERADMIN-curated public media gallery (pictures + uploaded/linked videos), display order. */
    @GetMapping("/media")
    public List<Map<String, Object>> media() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (LandingMedia m : landingMediaRepository.findAllByOrderBySortOrderAscIdAsc()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", m.getId());
            row.put("type", m.getType());
            row.put("imageBase64", m.getImageBase64());
            row.put("videoUrl", m.getVideoUrl());
            row.put("videoBase64", m.getVideoBase64());
            row.put("title", m.getTitle());
            row.put("category", m.getCategory());
            out.add(row);
        }
        return out;
    }
}
