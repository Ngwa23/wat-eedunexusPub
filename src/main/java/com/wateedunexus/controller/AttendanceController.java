package com.wateedunexus.controller;

import com.wateedunexus.model.Attendance;
import com.wateedunexus.repository.AttendanceRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController extends AbstractCrudController<Attendance> {

    private final AttendanceRepository attendanceRepository;

    public AttendanceController(AttendanceRepository repository) {
        super(repository);
        this.attendanceRepository = repository;
    }

    @GetMapping("/by-date")
    public List<Attendance> byDate(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return attendanceRepository.findByDate(date);
    }
}
