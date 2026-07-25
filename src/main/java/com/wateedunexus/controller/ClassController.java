package com.wateedunexus.controller;

import com.wateedunexus.model.SchoolClass;
import com.wateedunexus.repository.SchoolClassRepository;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/classes")
public class ClassController extends AbstractCrudController<SchoolClass> {
    public ClassController(SchoolClassRepository repository) {
        super(repository);
    }
}
