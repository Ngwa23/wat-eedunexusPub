package com.wateedunexus.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request/response shapes for the public marketing site's live chat widget — see
 * PublicChatbotController / PublicChatbotService. Anonymous and unauthenticated (same
 * trust level as PublicMessageRequest), so every field is size/shape-bounded here rather
 * than trusted from the client.
 */
public class ChatbotDtos {

    /** One earlier turn the visitor's browser is replaying back so the reply stays on-topic. */
    public record ChatTurn(
            @NotBlank @Pattern(regexp = "user|assistant") String role,
            @NotBlank @Size(max = 4000) String content) {
    }

    public record ChatbotRequest(
            @NotBlank @Size(max = 2000) String message,
            @Valid List<@Valid ChatTurn> history) {
    }

    public record ChatbotResponse(String reply) {
    }

    private ChatbotDtos() {
    }
}
