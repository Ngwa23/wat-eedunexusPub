package com.wateedunexus.dto;

import com.wateedunexus.model.Currency;
import com.wateedunexus.model.DocumentTheme;
import com.wateedunexus.model.SchoolLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class SchoolDtos {

    /** "#rrggbb" only — these values get injected as CSS custom properties on every printable
        document (see branding.js), so they're validated server-side too, not just by the
        &lt;input type="color"&gt; picker in the dashboard. */
    private static final String HEX_COLOR = "^#[0-9A-Fa-f]{6}$";

    /**
     * Creates a school and, if adminEmail is set, that school's first ADMIN account in the
     * same call (a school with no way to log in is useless). Leave adminEmail blank to create
     * the school only.
     *
     * level drives one-time auto-seeding of that level's classes and subjects (Cameroon
     * curriculum — see SchoolCurriculumService); defaults to PRIMARY if omitted. currency
     * defaults to XAF (Cameroonian franc) if omitted.
     */
    public record SchoolCreateRequest(
            @NotBlank String code,
            @NotBlank String name,
            String address,
            String phone,
            String email,
            String motto,
            String logoBase64,
            DocumentTheme documentTheme,
            SchoolLevel level,
            Currency currency,
            @Pattern(regexp = HEX_COLOR, message = "must be a hex color like #1e3a8a") String primaryColor,
            @Pattern(regexp = HEX_COLOR, message = "must be a hex color like #1e3a8a") String secondaryColor,
            String adminName,
            String adminEmail,
            String adminPassword) {
    }

    public record SchoolUpdateRequest(
            @NotBlank String name,
            String address,
            String phone,
            String email,
            String motto,
            String logoBase64,
            DocumentTheme documentTheme,
            Currency currency,
            @Pattern(regexp = HEX_COLOR, message = "must be a hex color like #1e3a8a") String primaryColor,
            @Pattern(regexp = HEX_COLOR, message = "must be a hex color like #1e3a8a") String secondaryColor,
            Boolean active) {
    }

    /**
     * Clones a school's branding + structure (classes, subjects, fee schedule) into a brand new
     * school under a new code. Deliberately does NOT copy people or activity data (students,
     * staff, parents, grades, attendance, fee invoices, user accounts) — a duplicate is a fresh
     * template, not a second copy of an existing student body. name defaults to "<source> (Copy)"
     * if left blank.
     */
    public record SchoolDuplicateRequest(@NotBlank String code, String name) {
    }
}
