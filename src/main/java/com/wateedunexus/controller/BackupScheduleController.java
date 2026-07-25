package com.wateedunexus.controller;

import com.wateedunexus.model.BackupSchedule;
import com.wateedunexus.model.School;
import com.wateedunexus.repository.BackupScheduleRepository;
import com.wateedunexus.repository.SchoolRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SUPERADMIN-only CRUD for recurring backup/restore schedules — see {@link BackupSchedule}.
 * Actually running them on schedule happens in {@link com.wateedunexus.service.BackupScheduleRunner}.
 */
@RestController
@RequestMapping("/api/backup-schedules")
@PreAuthorize("hasRole('SUPERADMIN')")
public class BackupScheduleController {

    private final BackupScheduleRepository repository;
    private final SchoolRepository schoolRepository;

    public BackupScheduleController(BackupScheduleRepository repository, SchoolRepository schoolRepository) {
        this.repository = repository;
        this.schoolRepository = schoolRepository;
    }

    /** Every schedule, each row's school name/code resolved live (not stored) so it never goes
        stale if the school is later renamed. */
    @GetMapping
    public List<Map<String, Object>> list() {
        return repository.findAll().stream().map(this::toRow).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> create(@RequestBody BackupSchedule body) {
        body.setId(null);
        validate(body);
        return toRow(repository.save(body));
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable Long id, @RequestBody BackupSchedule body) {
        BackupSchedule existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found: " + id));
        body.setId(id);
        body.setLastRunAt(existing.getLastRunAt());
        validate(body);
        return toRow(repository.save(body));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found: " + id);
        }
        repository.deleteById(id);
    }

    private void validate(BackupSchedule s) {
        if (s.getScopeSchoolId() != null && !schoolRepository.existsById(s.getScopeSchoolId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown school: " + s.getScopeSchoolId());
        }
        if (s.getHour() < 0 || s.getHour() > 23 || s.getMinute() < 0 || s.getMinute() > 59) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Time must be a valid hour (0-23) and minute (0-59).");
        }
        if (s.getFrequency() == BackupSchedule.Frequency.WEEKLY
                && (s.getDayOfWeek() == null || s.getDayOfWeek() < 1 || s.getDayOfWeek() > 7)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Weekly schedules need a day of week (1-7).");
        }
        if (s.getFrequency() == BackupSchedule.Frequency.MONTHLY
                && (s.getDayOfMonth() == null || s.getDayOfMonth() < 1 || s.getDayOfMonth() > 28)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Monthly schedules need a day of month (1-28).");
        }
    }

    private Map<String, Object> toRow(BackupSchedule s) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", s.getId());
        row.put("scopeSchoolId", s.getScopeSchoolId());
        if (s.getScopeSchoolId() != null) {
            School school = schoolRepository.findById(s.getScopeSchoolId()).orElse(null);
            row.put("scopeSchoolName", school != null ? school.getName() : null);
            row.put("scopeSchoolCode", school != null ? school.getCode() : null);
        } else {
            row.put("scopeSchoolName", null);
            row.put("scopeSchoolCode", null);
        }
        row.put("action", s.getAction());
        row.put("frequency", s.getFrequency());
        row.put("hour", s.getHour());
        row.put("minute", s.getMinute());
        row.put("dayOfWeek", s.getDayOfWeek());
        row.put("dayOfMonth", s.getDayOfMonth());
        row.put("enabled", s.isEnabled());
        row.put("lastRunAt", s.getLastRunAt());
        return row;
    }
}
