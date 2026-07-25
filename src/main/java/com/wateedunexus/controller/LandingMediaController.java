package com.wateedunexus.controller;

import com.wateedunexus.model.LandingMedia;
import com.wateedunexus.repository.LandingMediaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * SUPERADMIN-only CRUD for the public site's media gallery — see {@link LandingMedia}. Public
 * reads happen instead through {@link PublicController#media()} (permitAll, /api/public/media).
 * Not tenant data, so this doesn't extend AbstractCrudController (which assumes a schoolId);
 * it's a small, flat list instead — same shape as PlatformInquiry/LandingContent.
 */
@RestController
@RequestMapping("/api/landing-media")
@PreAuthorize("hasRole('SUPERADMIN')")
public class LandingMediaController {

    private final LandingMediaRepository repository;

    public LandingMediaController(LandingMediaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<LandingMedia> list() {
        return repository.findAllByOrderBySortOrderAscIdAsc();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LandingMedia create(@RequestBody LandingMedia body) {
        body.setId(null);
        return repository.save(body);
    }

    @PutMapping("/{id}")
    public LandingMedia update(@PathVariable Long id, @RequestBody LandingMedia body) {
        LandingMedia existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found: " + id));
        body.setId(id);
        body.setCreatedAt(existing.getCreatedAt());
        return repository.save(body);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found: " + id);
        }
        repository.deleteById(id);
    }
}
