package com.wateedunexus.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/**
 * A public contact-form (or chat) message directed at EEduNexus / World Advanced Technology
 * itself — not at any particular school (see PublicController: the visitor picks a target,
 * and "EEduNexus" routes here instead of into a school's Message inbox). Deliberately not
 * tenant-owned data: it's a platform-level lead (demo request, "onboard my school", support),
 * visible only to SUPERADMIN.
 */
@Entity
@Table(name = "platform_inquiries")
@Getter
@Setter
public class PlatformInquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String phone;
    private String subject;

    @Column(columnDefinition = "text")
    private String body;

    private String source = "CONTACT"; // CONTACT, CHAT
    private boolean read = false;
    private Instant createdAt = Instant.now();
}
