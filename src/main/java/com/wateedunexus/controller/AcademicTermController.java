package com.wateedunexus.controller;

import com.wateedunexus.model.AcademicTerm;
import com.wateedunexus.repository.AcademicTermRepository;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * SUPERADMIN-managed CRUD for a school's term periods (start/end dates). Read access is open
 * to every authenticated role — see SecurityConfig; only SUPERADMIN can create/edit/delete.
 */
@RestController
@RequestMapping("/api/academic-terms")
public class AcademicTermController extends AbstractCrudController<AcademicTerm> {
    public AcademicTermController(AcademicTermRepository repository) {
        super(repository);
    }
}
