package com.wateedunexus.model;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.TenantId;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * One term period on a school's academic calendar (e.g. "Term 1", 2025-09-01 to 2025-12-13) —
 * SUPERADMIN-managed, per school. Purely informational (dates shown on the calendar); the
 * fee schedule's own "term" matching key (see FeeScheduleLine) is a separate free-text field,
 * not a foreign key to this table.
 */
@Entity
@Table(name = "academic_terms")
@Getter
@Setter
// Soft delete: a delete flips `deleted` to true instead of removing the row, and every
// normal query is auto-filtered to deleted = false. The SUPERADMIN recycle bin reads/restores
// these rows via native SQL (which bypasses the filter). See TrashController.
@SQLDelete(sql = "UPDATE academic_terms SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class AcademicTerm implements Identifiable, TenantOwned {

    /** Soft-delete flag (managed by @SQLDelete/@SQLRestriction). */
    private boolean deleted = false;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tenant column — Hibernate auto-stamps it on insert and auto-filters every query by it. */
    @TenantId
    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(nullable = false)
    private String name;

    private String academicYear;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;
}
