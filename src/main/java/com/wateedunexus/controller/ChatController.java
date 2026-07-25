package com.wateedunexus.controller;

import com.wateedunexus.model.ChatMessage;
import com.wateedunexus.model.User;
import com.wateedunexus.repository.ChatMessageRepository;
import com.wateedunexus.repository.UserRepository;
import com.wateedunexus.security.TenantContext;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Direct messages between any two logged-in accounts in the same school — staff, teachers,
 * students and parents can all message each other (see ChatMessage). Any authenticated role can
 * use this; the only access rule is participancy (you can only read/send in threads you're
 * actually part of, checked here rather than by role), enforced on every endpoint below.
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    public record SendRequest(Long recipientId, @NotBlank String body) {}

    private final ChatMessageRepository messages;
    private final UserRepository users;

    public ChatController(ChatMessageRepository messages, UserRepository users) {
        this.messages = messages;
        this.users = users;
    }

    private User currentUser(Authentication auth) {
        return users.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account not found."));
    }

    /** Every other enabled account in this school — who a chat can be started with. */
    @GetMapping("/contacts")
    public List<Map<String, Object>> contacts(Authentication auth) {
        User me = currentUser(auth);
        Long tenant = TenantContext.currentSchoolId();
        return users.findAll().stream()
                .filter(u -> u.isEnabled() && !u.getId().equals(me.getId())
                        && tenant != null && tenant.equals(u.getSchoolId()))
                .sorted(Comparator.comparing(User::getFullName, String.CASE_INSENSITIVE_ORDER))
                .map(u -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", u.getId());
                    m.put("fullName", u.getFullName());
                    m.put("role", u.getRole().name());
                    return m;
                })
                .toList();
    }

    /** One row per distinct conversation partner, most recently active first — powers the
        conversation list. Polled by the dashboard every few seconds while the Chat page is open
        so new messages/conversations show up without a manual refresh (no WebSocket needed for
        a school-scale message volume). */
    @GetMapping("/conversations")
    public List<Map<String, Object>> conversations(Authentication auth) {
        User me = currentUser(auth);
        List<ChatMessage> mine = messages.findBySenderIdOrRecipientIdOrderByCreatedAtDesc(me.getId(), me.getId());

        // Keep only the newest message per partner (the list is already newest-first), and
        // count how many of THEIRS to ME are still unread.
        Map<Long, Map<String, Object>> byPartner = new LinkedHashMap<>();
        Map<Long, Integer> unread = new LinkedHashMap<>();
        for (ChatMessage cm : mine) {
            boolean iSent = cm.getSenderId().equals(me.getId());
            Long partnerId = iSent ? cm.getRecipientId() : cm.getSenderId();
            String partnerName = iSent ? cm.getRecipientName() : cm.getSenderName();
            if (!iSent && cm.getReadAt() == null) unread.merge(partnerId, 1, Integer::sum);
            byPartner.computeIfAbsent(partnerId, k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("userId", partnerId);
                m.put("userName", partnerName);
                m.put("lastMessage", cm.getBody());
                m.put("lastAt", cm.getCreatedAt());
                m.put("mine", iSent);
                return m;
            });
        }
        for (Map.Entry<Long, Map<String, Object>> e : byPartner.entrySet()) {
            e.getValue().put("unreadCount", unread.getOrDefault(e.getKey(), 0));
        }
        return byPartner.values().stream()
                .sorted((a, b) -> ((Instant) b.get("lastAt")).compareTo((Instant) a.get("lastAt")))
                .toList();
    }

    /** The full thread with one partner, oldest first; marks their messages to me as read. */
    @GetMapping("/with/{userId}")
    public List<ChatMessage> withUser(@PathVariable Long userId, Authentication auth) {
        User me = currentUser(auth);
        List<ChatMessage> thread = messages.findBySenderIdAndRecipientIdOrRecipientIdAndSenderIdOrderByCreatedAtAsc(
                me.getId(), userId, me.getId(), userId);

        boolean changed = false;
        for (ChatMessage cm : thread) {
            if (cm.getRecipientId().equals(me.getId()) && cm.getReadAt() == null) {
                cm.setReadAt(Instant.now());
                changed = true;
            }
        }
        if (changed) messages.saveAll(thread);
        return thread;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChatMessage send(@RequestBody SendRequest req, Authentication auth) {
        if (req.body() == null || req.body().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message body is required.");
        }
        User me = currentUser(auth);
        Long tenant = TenantContext.currentSchoolId();
        User recipient = users.findById(req.recipientId())
                .filter(u -> u.isEnabled() && tenant != null && tenant.equals(u.getSchoolId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipient not found in this school."));

        ChatMessage cm = new ChatMessage();
        cm.setSenderId(me.getId());
        cm.setSenderName(me.getFullName());
        cm.setRecipientId(recipient.getId());
        cm.setRecipientName(recipient.getFullName());
        cm.setBody(req.body().trim());
        return messages.save(cm);
    }
}
