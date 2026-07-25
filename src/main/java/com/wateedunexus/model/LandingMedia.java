package com.wateedunexus.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * One picture or video shown in the public marketing site's media gallery (publicity,
 * announcements, or anything else a SUPERADMIN wants to showcase) — see PublicController#media
 * for the public read and LandingMediaController for SUPERADMIN CRUD. Deliberately not
 * tenant-owned (no @TenantId), same as {@link LandingContent}: this is platform-level content,
 * not any one school's. No soft delete either — unlike tenant data there's no per-school
 * recycle bin for this, so a delete here is a plain, permanent DELETE.
 */
@Entity
@Table(name = "landing_media")
@Getter
@Setter
public class LandingMedia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** IMAGE or VIDEO — decides whether imageBase64 or videoUrl is used when rendering. */
    @Column(nullable = false)
    private String type;

    /** Uploaded picture, present when type = IMAGE. */
    @Column(columnDefinition = "text")
    private String imageBase64;

    /** A YouTube/Vimeo/direct video link, present when type = VIDEO and no file was uploaded —
        embedded on the public site. */
    private String videoUrl;

    /** An uploaded video file, present when type = VIDEO and a link wasn't used instead. Takes
        priority over videoUrl when both are set. Capped client-side (~20MB) since — like every
        other upload in this app — it's stored as base64 in the database, not a separate file
        store. */
    @Column(columnDefinition = "text")
    private String videoBase64;

    private String title;

    /** PUBLICITY, ANNOUNCEMENT, or OTHER — lets the public page group/label items. */
    @Column(nullable = false)
    private String category = "OTHER";

    /** Display order in the public gallery. */
    private Integer sortOrder = 0;

    private Instant createdAt = Instant.now();
}
