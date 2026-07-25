package com.wateedunexus.model;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.TenantId;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * One message in a direct conversation between two logged-in accounts in the same school —
 * staff, teachers, students and parents can all message each other (see ChatController). Not
 * a "conversation" entity of its own: a thread between two users is just every ChatMessage
 * where they're the sender/recipient pair, in either direction, ordered by createdAt.
 */
@Entity
@Table(name = "chat_messages")
@Getter
@Setter
// Soft delete: a delete flips `deleted` to true instead of removing the row, and every
// normal query is auto-filtered to deleted = false. The SUPERADMIN recycle bin reads/restores
// these rows via native SQL (which bypasses the filter). See TrashController.
@SQLDelete(sql = "UPDATE chat_messages SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class ChatMessage implements Identifiable, TenantOwned {

    /** Soft-delete flag (managed by @SQLDelete/@SQLRestriction). */
    private boolean deleted = false;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tenant column — Hibernate auto-stamps it on insert and auto-filters every query by it. */
    @TenantId
    @Column(name = "school_id", nullable = false)
    private Long schoolId;

    @Column(name = "sender_id", nullable = false)
    private Long senderId;
    @Column(name = "sender_name", nullable = false)
    private String senderName;

    @Column(name = "recipient_id", nullable = false)
    private Long recipientId;
    @Column(name = "recipient_name", nullable = false)
    private String recipientName;

    @Column(columnDefinition = "text", nullable = false)
    private String body;

    private Instant createdAt = Instant.now();

    /** Null until the recipient has opened the conversation (see ChatController#withUser). */
    private Instant readAt;
}
