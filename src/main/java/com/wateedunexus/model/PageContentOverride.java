package com.wateedunexus.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * A SUPERADMIN-set replacement value for one piece of content on the public marketing site
 * (index.html) or the login page (login.html) — any text block carrying a {@code data-i18n}
 * attribute, or either of the two {@code data-editimg} photos on index.html. Keyed by that
 * same attribute value (e.g. "hero.title1", "about.p2", "principal"), so the frontend applies
 * an override by matching it straight back to the element it came from — see
 * PublicController#pageContent (public read) and PageContentController (SUPERADMIN CRUD).
 *
 * Deliberately not tenant-owned (no @TenantId), same as {@link LandingContent}: this is
 * platform-level content, not any one school's. No row = no override = the static text/image
 * already in the HTML is shown, so there's nothing to seed or default here.
 */
@Entity
@Table(name = "page_content_overrides")
@Getter
@Setter
public class PageContentOverride {

    @Id
    @Column(name = "content_key")
    private String contentKey;

    /** TEXT (matches a data-i18n element) or IMAGE (matches a data-editimg element). */
    @Column(nullable = false)
    private String contentType;

    @Column(columnDefinition = "text")
    private String contentValue;
}
