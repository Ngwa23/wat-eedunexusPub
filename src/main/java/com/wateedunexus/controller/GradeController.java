package com.wateedunexus.controller;

import com.wateedunexus.model.Grade;
import com.wateedunexus.repository.GradeRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/grades")
public class GradeController extends AbstractCrudController<Grade> {

    private final GradeRepository gradeRepository;

    public GradeController(GradeRepository repository) {
        super(repository);
        this.gradeRepository = repository;
    }

    @GetMapping("/student/{studentId}")
    public List<Grade> byStudent(@PathVariable Long studentId,
                                 @RequestParam(required = false) String term) {
        if (term != null && !term.isBlank()) {
            return gradeRepository.findByStudentIdAndTerm(studentId, term);
        }
        return gradeRepository.findByStudentId(studentId);
    }
}
