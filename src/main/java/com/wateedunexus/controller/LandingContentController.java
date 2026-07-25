package com.wateedunexus.controller;

import com.wateedunexus.model.LandingContent;
import com.wateedunexus.repository.LandingContentRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

/**
 * SUPERADMIN-only editing of the site logo — see {@link LandingContent}. Public reads happen
 * instead through {@link PublicController#content()} (permitAll, /api/public/content). Every
 * other public-site text/photo override lives in {@link PageContentController} instead.
 */
@RestController
@RequestMapping("/api/landing-content")
@PreAuthorize("hasRole('SUPERADMIN')")
public class LandingContentController {

    private final LandingContentRepository repository;

    public LandingContentController(LandingContentRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public LandingContent get() {
        return repository.findById(1L).orElseGet(() -> {
            LandingContent c = new LandingContent();
            c.setId(1L);
            return c;
        });
    }

    @PutMapping
    public LandingContent update(@RequestBody Map<String, String> body) {
        LandingContent c = repository.findById(1L).orElseGet(() -> {
            LandingContent fresh = new LandingContent();
            fresh.setId(1L);
            return fresh;
        });
        if (body.containsKey("logoBase64")) c.setLogoBase64(body.get("logoBase64"));
        c.setUpdatedAt(Instant.now());
        return repository.save(c);
    }
}
