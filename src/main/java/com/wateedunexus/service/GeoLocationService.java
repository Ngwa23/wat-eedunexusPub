package com.wateedunexus.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wateedunexus.model.LoginAudit;
import com.wateedunexus.repository.LoginAuditRepository;
import com.wateedunexus.security.RequestMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Best-effort "City, Country" for an audit row's IP address. Deliberately non-blocking and
 * fire-and-forget: a login/logout must never wait on, or fail because of, a third-party
 * service being slow or down — see AsyncConfig for the small dedicated thread pool this runs
 * on, kept fully separate from the request-handling threads.
 *
 * Uses ip-api.com's free, keyless endpoint. Private/local addresses (the norm in this dev/
 * Docker environment) are labeled "Local Network" without ever making a network call.
 */
@Service
public class GeoLocationService {

    private static final Logger log = LoggerFactory.getLogger(GeoLocationService.class);

    private final LoginAuditRepository auditRepository;
    private final ObjectMapper objectMapper;
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    public GeoLocationService(LoginAuditRepository auditRepository, ObjectMapper objectMapper) {
        this.auditRepository = auditRepository;
        this.objectMapper = objectMapper;
    }

    @Async("auditExecutor")
    public void resolveAndUpdate(Long auditId, String ip) {
        String location = resolve(ip);
        if (location == null) return;
        auditRepository.findById(auditId).ifPresent(row -> {
            row.setLocation(location);
            auditRepository.save(row);
        });
    }

    private String resolve(String ip) {
        if (RequestMetadata.isPrivateOrLocal(ip)) {
            return "Local Network";
        }
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://ip-api.com/json/" + ip + "?fields=status,country,city"))
                    .timeout(Duration.ofSeconds(3))
                    .GET()
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) return null;

            JsonNode json = objectMapper.readTree(response.body());
            if (!"success".equals(json.path("status").asText())) return null;

            String city = json.path("city").asText("");
            String country = json.path("country").asText("");
            String combined = (city.isBlank() ? "" : city + ", ") + country;
            return combined.isBlank() ? null : combined;
        } catch (Exception e) {
            // Never propagate — this is best-effort enrichment, not a critical path.
            log.debug("Geo-IP lookup failed for {}: {}", ip, e.getMessage());
            return null;
        }
    }
}
