package com.wateedunexus.controller;

import com.wateedunexus.dto.ChatbotDtos.ChatbotRequest;
import com.wateedunexus.dto.ChatbotDtos.ChatbotResponse;
import com.wateedunexus.security.RequestMetadata;
import com.wateedunexus.service.PublicChatbotService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Real, conversational AI replies for the public marketing site's chat widget — see
 * PublicChatbotService for the model call and its "platform only, no private data" boundary.
 * Anonymous and unauthenticated like the rest of /api/public/** (see SecurityConfig), so it's
 * the one endpoint here that spends real money per request — guarded by a per-IP rate limit
 * to keep a script from running up the Anthropic bill.
 */
@RestController
@RequestMapping("/api/public/chatbot")
public class PublicChatbotController {

    private static final int MAX_REQUESTS_PER_WINDOW = 20;
    private static final Duration WINDOW = Duration.ofMinutes(10);

    private final PublicChatbotService chatbotService;
    private final ConcurrentHashMap<String, Deque<Instant>> hitsByIp = new ConcurrentHashMap<>();

    public PublicChatbotController(PublicChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @PostMapping
    public ChatbotResponse chat(@Valid @RequestBody ChatbotRequest req, HttpServletRequest httpReq) {
        String ip = RequestMetadata.clientIp(httpReq);
        if (!allow(ip)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Too many messages — please wait a few minutes and try again.");
        }
        String reply = chatbotService.reply(req.message(), req.history());
        return new ChatbotResponse(reply);
    }

    /** Sliding window: at most MAX_REQUESTS_PER_WINDOW hits per IP per WINDOW. */
    private boolean allow(String ip) {
        Instant now = Instant.now();
        Deque<Instant> hits = hitsByIp.computeIfAbsent(ip, k -> new ArrayDeque<>());
        synchronized (hits) {
            while (!hits.isEmpty() && Duration.between(hits.peekFirst(), now).compareTo(WINDOW) > 0) {
                hits.pollFirst();
            }
            if (hits.size() >= MAX_REQUESTS_PER_WINDOW) {
                return false;
            }
            hits.addLast(now);
            return true;
        }
    }
}
