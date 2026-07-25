package com.wateedunexus.controller;

import com.wateedunexus.model.FeeScheduleLine;
import com.wateedunexus.repository.FeeScheduleLineRepository;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * SUPERADMIN-managed CRUD for a school's fee schedule (Registration, Term 1/2/3, and any other
 * fee lines the school needs). Read access is broader — see SecurityConfig — so school staff
 * and families can see the fee structure; only SUPERADMIN can create/edit/delete lines.
 */
@RestController
@RequestMapping("/api/fee-schedule")
public class FeeScheduleController extends AbstractCrudController<FeeScheduleLine> {
    public FeeScheduleController(FeeScheduleLineRepository repository) {
        super(repository);
    }
}
