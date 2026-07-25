package com.wateedunexus.controller;

import com.wateedunexus.model.Appointment;
import com.wateedunexus.repository.AppointmentRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Public: POST /api/appointments (schedule request from landing page).
 * Protected: GET/PUT/DELETE (staff manage appointments).
 */
@RestController
@RequestMapping("/api/appointments")
public class AppointmentController extends AbstractCrudController<Appointment> {

    private final AppointmentRepository appointmentRepository;

    public AppointmentController(AppointmentRepository repository) {
        super(repository);
        this.appointmentRepository = repository;
    }

    @Override
    @GetMapping
    public List<Appointment> list() {
        return appointmentRepository.findAllByOrderByCreatedAtDesc();
    }
}
