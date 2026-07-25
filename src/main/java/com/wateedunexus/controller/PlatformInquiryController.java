package com.wateedunexus.controller;

import com.wateedunexus.model.PlatformInquiry;
import com.wateedunexus.repository.PlatformInquiryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Inquiries visitors directed at EEduNexus/World Advanced Technology itself (not any school)
 * via the public contact form or chat widget — see PublicController#submitMessage. SUPERADMIN
 * only: this is the platform's own lead inbox, not tenant data.
 */
@RestController
@RequestMapping("/api/platform-inquiries")
@PreAuthorize("hasRole('SUPERADMIN')")
public class PlatformInquiryController {

    private final PlatformInquiryRepository repository;

    public PlatformInquiryController(PlatformInquiryRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<PlatformInquiry> list() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    @PutMapping("/{id}/read")
    public PlatformInquiry markRead(@PathVariable Long id) {
        PlatformInquiry inq = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found: " + id));
        inq.setRead(!inq.isRead());
        return repository.save(inq);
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
