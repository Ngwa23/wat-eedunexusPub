package com.wateedunexus.model;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.TenantId;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "students")
@Getter
@Setter
// Soft delete: a delete flips `deleted` to true instead of removing the row, and every
// normal query is auto-filtered to deleted = false. The SUPERADMIN recycle bin reads/restores
// these rows via native SQL (which bypasses the filter). See TrashController.
@SQLDelete(sql = "UPDATE students SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class Student implements Identifiable, TenantOwned {

    /** Soft-delete flag (managed by @SQLDelete/@SQLRestriction). */
    private boolean deleted = false;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tenant column — Hibernate auto-stamps it on insert and auto-filters every query by it. */
    @TenantId
    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    private String admissionNo;

    @Column(nullable = false)
    private String fullName;

    private LocalDate dateOfBirth;
    private String gender;
    private String className;
    private String guardianName;
    private String guardianPhone;
    private Long guardianId;
    private String email;
    private String phone;
    private String address;
    private String bloodGroup;
    private String nationality;

    @Column(columnDefinition = "text")
    private String photoBase64;

    private LocalDate enrollmentDate = LocalDate.now();
    private String status = "ACTIVE";

    /** True if this pupil is repeating their current class — feeds the repeater count shown
        on class-wide report cards (see ReportCardService#buildClass). */
    private boolean repeater = false;
}
