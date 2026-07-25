package com.wateedunexus.controller;

import com.wateedunexus.model.Personnel;
import com.wateedunexus.repository.PersonnelRepository;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/personnel")
public class PersonnelController extends AbstractCrudController<Personnel> {
    public PersonnelController(PersonnelRepository repository) {
        super(repository);
    }
}
