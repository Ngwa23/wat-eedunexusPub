package com.wateedunexus.model;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.TenantId;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "subjects")
@Getter
@Setter
// Soft delete: a delete flips `deleted` to true instead of removing the row, and every
// normal query is auto-filtered to deleted = false. The SUPERADMIN recycle bin reads/restores
// these rows via native SQL (which bypasses the filter). See TrashController.
@SQLDelete(sql = "UPDATE subjects SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class Subject implements Identifiable, TenantOwned {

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

    private String code;
    private Integer coefficient = 1;

    /** Which class group this subject is taught in (e.g. "Level 1", "Nursery") — NULL means it
        applies school-wide, which is how every school worked before this field existed. */
    @Column(name = "class_group")
    private String classGroup;

    /** How this subject is graded (e.g. "Oral / Written / Practical / Attitude"), for schools
        whose curriculum specifies assessment components per subject rather than a single mark. */
    @Column(name = "assessment_method")
    private String assessmentMethod;
}
