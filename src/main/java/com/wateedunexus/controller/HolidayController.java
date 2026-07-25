package com.wateedunexus.controller;

import com.wateedunexus.model.Holiday;
import com.wateedunexus.repository.HolidayRepository;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * SUPERADMIN-managed CRUD for a school's holidays/breaks. Read access is open to every
 * authenticated role — see SecurityConfig; only SUPERADMIN can create/edit/delete.
 */
@RestController
@RequestMapping("/api/holidays")
public class HolidayController extends AbstractCrudController<Holiday> {
    public HolidayController(HolidayRepository repository) {
        super(repository);
    }
}
