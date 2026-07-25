package com.wateedunexus.controller;

import com.wateedunexus.model.Announcement;
import com.wateedunexus.repository.AnnouncementRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController extends AbstractCrudController<Announcement> {

    private final AnnouncementRepository announcementRepository;

    public AnnouncementController(AnnouncementRepository repository) {
        super(repository);
        this.announcementRepository = repository;
    }

    @Override
    @GetMapping
    public List<Announcement> list() {
        return announcementRepository.findAllByOrderByCreatedAtDesc();
    }
}
