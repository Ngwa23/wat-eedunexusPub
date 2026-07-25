package com.wateedunexus.controller;

import com.wateedunexus.model.Parent;
import com.wateedunexus.repository.ParentRepository;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/parents")
public class ParentController extends AbstractCrudController<Parent> {
    public ParentController(ParentRepository repository) {
        super(repository);
    }
}
