package com.wateedunexus.model;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "schools")
@Getter
@Setter
// Soft delete: a delete flips `deleted` to true instead of removing the row, and every
// normal query is auto-filtered to deleted = false. The SUPERADMIN recycle bin reads/restores
// these rows via native SQL (which bypasses the filter). See TrashController.
@SQLDelete(sql = "UPDATE schools SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class School implements Identifiable {

    /** Soft-delete flag (managed by @SQLDelete/@SQLRestriction). */
    private boolean deleted = false;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Short, unique, upper-cased slug (e.g. "FAITH", "VEC") — the tenant's human-friendly key. */
    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    private String address;
    private String phone;
    private String email;

    /** Shown directly under the logo on every printable document (report cards, ID cards,
        invoices, ...) — e.g. "Godliness, Hardwork and Excellence". */
    private String motto;

    /** Shown on every document (invoices, ID cards, report cards, ...) tied to this school. */
    @Column(columnDefinition = "text")
    private String logoBase64;

    /** Which layout style (see {@link DocumentTheme}) this school's documents render in. */
    @Enumerated(EnumType.STRING)
    @Column(name = "document_theme", nullable = false)
    private DocumentTheme documentTheme = DocumentTheme.CLASSIC;

    /** Education level — set once at creation, used to auto-seed its classes/subjects. */
    @Enumerated(EnumType.STRING)
    @Column(name = "school_level", nullable = false)
    private SchoolLevel level = SchoolLevel.PRIMARY;

    /** Currency this school bills and reports in. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Currency currency = Currency.XAF;

    /** Brand colors ("#rrggbb") for this school's printable documents (report cards, ID
        cards, invoices, vouchers, financial reports) — see css/doc-themes.css and branding.js,
        which compute lighter/darker variants from these two at render time. */
    @Column(name = "primary_color", nullable = false, length = 7)
    private String primaryColor = "#1e3a8a";

    @Column(name = "secondary_color", nullable = false, length = 7)
    private String secondaryColor = "#d4a537";

    private boolean active = true;

    private Instant createdAt = Instant.now();
}
