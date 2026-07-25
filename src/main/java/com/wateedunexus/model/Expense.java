package com.wateedunexus.model;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.TenantId;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "expenses")
@Getter
@Setter
// Soft delete: a delete flips `deleted` to true instead of removing the row, and every
// normal query is auto-filtered to deleted = false. The SUPERADMIN recycle bin reads/restores
// these rows via native SQL (which bypasses the filter). See TrashController.
@SQLDelete(sql = "UPDATE expenses SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class Expense implements Identifiable, TenantOwned {

    /** Soft-delete flag (managed by @SQLDelete/@SQLRestriction). */
    private boolean deleted = false;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tenant column — Hibernate auto-stamps it on insert and auto-filters every query by it. */
    @TenantId
    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    private String category;      // Salaries, Utilities, Supplies, Maintenance, ...
    private String description;
    private String payee;         // vendor / recipient

    private Double amount = 0.0;
    private LocalDate date = LocalDate.now();

    private String paymentMethod; // CASH, CARD, MOBILE_MONEY, BANK_TRANSFER
    private String reference;
    private String status = "PAID"; // PAID, PENDING

    @Column(columnDefinition = "text")
    private String notes;
}
