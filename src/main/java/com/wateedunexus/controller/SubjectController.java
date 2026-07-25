package com.wateedunexus.controller;

import com.wateedunexus.model.Subject;
import com.wateedunexus.repository.SubjectRepository;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/subjects")
public class SubjectController extends AbstractCrudController<Subject> {
    public SubjectController(SubjectRepository repository) {
        super(repository);
    }
}
