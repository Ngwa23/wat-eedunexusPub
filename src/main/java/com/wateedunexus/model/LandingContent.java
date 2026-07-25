package com.wateedunexus.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * SUPERADMIN-editable site logo for the public marketing site, login page and dashboard.
 * Deliberately not tenant-owned (no @TenantId), same as {@link PlatformInquiry}: this belongs
 * to the platform's own site, not any one school. Always exactly one row (id = 1) — see
 * V16__landing_content.sql, which inserts it — so reads never need to handle a missing row
 * beyond a defensive default.
 *
 * Every other piece of public-site content (the hero message, "Our Story" photo, and every
 * other text block/photo on index.html and login.html) now lives in the more general
 * {@link PageContentOverride} instead — see V20__page_content_overrides.sql, which migrated
 * this entity's former heroBadgeText/aboutPhotoBase64 fields into that table.
 */
@Entity
@Table(name = "landing_content")
@Getter
@Setter
public class LandingContent {

    @Id
    private Long id;

    /** Replaces the "EN" text mark in the nav/sidebar wherever the site's brand logo appears. */
    @Column(columnDefinition = "text")
    private String logoBase64;

    private Instant updatedAt = Instant.now();
}
