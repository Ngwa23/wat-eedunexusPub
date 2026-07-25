package com.wateedunexus.controller;

import com.wateedunexus.model.Teacher;
import com.wateedunexus.repository.TeacherRepository;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teachers")
public class TeacherController extends AbstractCrudController<Teacher> {
    public TeacherController(TeacherRepository repository) {
        super(repository);
    }
}
