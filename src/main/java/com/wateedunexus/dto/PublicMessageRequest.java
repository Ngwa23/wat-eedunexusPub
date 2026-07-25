package com.wateedunexus.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * A contact-form (or chat) submission from an anonymous visitor. schoolId picks the target:
 * a specific school's Message inbox, or — left null — EEduNexus/World Advanced Technology
 * itself (routed to PlatformInquiry instead). See PublicController#messages.
 */
public record PublicMessageRequest(
        @NotBlank String name,
        String email,
        String phone,
        String subject,
        @NotBlank String body,
        String source,
        Long schoolId) {
}
