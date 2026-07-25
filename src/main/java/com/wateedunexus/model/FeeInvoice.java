package com.wateedunexus.model;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.TenantId;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "fee_invoices")
@Getter
@Setter
// Soft delete: a delete flips `deleted` to true instead of removing the row, and every
// normal query is auto-filtered to deleted = false. The SUPERADMIN recycle bin reads/restores
// these rows via native SQL (which bypasses the filter). See TrashController.
@SQLDelete(sql = "UPDATE fee_invoices SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class FeeInvoice implements Identifiable, TenantOwned {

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
    private String description;
    private String term;
    private String academicYear;

    private Double amount = 0.0;
    private Double amountPaid = 0.0;

    private LocalDate dueDate;
    private LocalDate paidDate;

    private String status = "UNPAID"; // UNPAID, PARTIAL, PAID
    private String method;            // CASH, CARD, MOBILE_MONEY, BANK_TRANSFER
    private String reference;
}
