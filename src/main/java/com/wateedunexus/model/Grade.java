package com.wateedunexus.model;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.TenantId;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "grades")
@Getter
@Setter
// Soft delete: a delete flips `deleted` to true instead of removing the row, and every
// normal query is auto-filtered to deleted = false. The SUPERADMIN recycle bin reads/restores
// these rows via native SQL (which bypasses the filter). See TrashController.
@SQLDelete(sql = "UPDATE grades SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class Grade implements Identifiable, TenantOwned {

    /** Soft-delete flag (managed by @SQLDelete/@SQLRestriction). */
    private boolean deleted = false;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tenant column — Hibernate auto-stamps it on insert and auto-filters every query by it. */
    @TenantId
    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    private Long studentId;
    private String studentName;
    private String className;
    private String subjectName;
    private Integer coefficient = 1;
    private String term;
    private String academicYear;
    private Double score;
    private Double maxScore = 100.0;
    private String letterGrade;
    private String remark;

    /** Per-assessment-component marks, matching a Subject's assessmentMethod breakdown (e.g.
        "Oral / Written / Practical / Attitude"). Not every subject uses all four — a subject
        graded "Oral / Practical" only just leaves writtenScore/attitudeScore blank. For French
        ("Oral / Écrit / Savoir Être") writtenScore holds Écrit and attitudeScore holds Savoir
        Être. {@code score} remains the Total, entered separately (see report-card.html). */
    @Column(name = "oral_score")
    private Double oralScore;
    @Column(name = "written_score")
    private Double writtenScore;
    @Column(name = "practical_score")
    private Double practicalScore;
    @Column(name = "attitude_score")
    private Double attitudeScore;
}
