package com.wateedunexus.controller;

import com.wateedunexus.model.PageContentOverride;
import com.wateedunexus.repository.PageContentOverrideRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SUPERADMIN-only bulk editing of every text block/photo override on the public site
 * (index.html) and login page (login.html) — see {@link PageContentOverride}. Public reads
 * happen instead through {@link PublicController#pageContent()} (permitAll,
 * /api/public/page-content). Not tenant data, so this is a flat key-value store rather than an
 * AbstractCrudController resource.
 */
@RestController
@RequestMapping("/api/page-content")
@PreAuthorize("hasRole('SUPERADMIN')")
public class PageContentController {

    /** One field in the dashboard's Page Content form: key + its type (TEXT/IMAGE) + the new value. */
    public record Entry(String key, String type, String value) {}

    private final PageContentOverrideRepository repository;

    public PageContentController(PageContentOverrideRepository repository) {
        this.repository = repository;
    }

    /** Every current override, key -> value. The dashboard's own field list already knows each
        key's type and default text, so only the current override value is needed here. */
    @GetMapping
    public Map<String, String> get() {
        Map<String, String> out = new LinkedHashMap<>();
        for (PageContentOverride o : repository.findAll()) {
            out.put(o.getContentKey(), o.getContentValue());
        }
        return out;
    }

    /** Bulk save: a blank/missing value deletes the override (reverting to the page's default
        text/photo); a non-blank value upserts it. */
    @PutMapping
    public Map<String, String> update(@RequestBody List<Entry> entries) {
        for (Entry e : entries) {
            if (e.value() == null || e.value().isBlank()) {
                repository.deleteById(e.key());
                continue;
            }
            PageContentOverride o = repository.findById(e.key()).orElseGet(PageContentOverride::new);
            o.setContentKey(e.key());
            o.setContentType(e.type());
            o.setContentValue(e.value());
            repository.save(o);
        }
        return get();
    }
}
