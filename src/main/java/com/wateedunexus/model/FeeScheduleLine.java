package com.wateedunexus.model;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.TenantId;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * One charge on a school's annual fee schedule (e.g. "Registration Fee", "Term 1 Tuition") —
 * SUPERADMIN-managed, per school. Auto-seeded with sensible defaults when a school is created
 * (see FeeScheduleSeedService, mirroring how SchoolCurriculumService seeds classes/subjects),
 * then freely add/edit/deletable afterwards. {@link com.wateedunexus.controller.FeeController}
 * reads these rows (ordered by sortOrder) to build the fee schedule, student statements, and
 * to provision a student's charge rows.
 */
@Entity
@Table(name = "fee_schedule_lines")
@Getter
@Setter
// Soft delete: a delete flips `deleted` to true instead of removing the row, and every
// normal query is auto-filtered to deleted = false. The SUPERADMIN recycle bin reads/restores
// these rows via native SQL (which bypasses the filter). See TrashController.
@SQLDelete(sql = "UPDATE fee_schedule_lines SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class FeeScheduleLine implements Identifiable, TenantOwned {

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
    private String label;

    /** Matching key used to bucket a student's FeeInvoice rows against this line (e.g. "Term 1"). */
    @Column(nullable = false)
    private String term;

    /** REGISTRATION, TUITION, or OTHER — drives which statement total this line rolls into. */
    @Column(nullable = false)
    private String category = "OTHER";

    @Column(nullable = false)
    private Double amount = 0.0;

    private String academicYear;

    /** Display/statement order (Registration, then Term 1, 2, 3, then any extras). */
    private Integer sortOrder = 0;

    /** Which class group this line applies to (e.g. "Class 1-5", "Class 6", "Nursery 2") —
        NULL means it applies school-wide, which is how every school worked before this field
        existed. See FeeController#classGroupFor for how a student's className maps to a group. */
    @Column(name = "class_group")
    private String classGroup;

    /** Fixed calendar deadline for this installment (e.g. 25 Sept); NULL falls back to the
        generic "+30 days from provisioning" behaviour used before this field existed. */
    @Column(name = "due_date")
    private LocalDate dueDate;
}
