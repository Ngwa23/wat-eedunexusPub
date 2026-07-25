package com.wateedunexus.service;

import com.wateedunexus.config.FeeSchedule;
import com.wateedunexus.model.FeeScheduleLine;
import com.wateedunexus.repository.FeeScheduleLineRepository;
import com.wateedunexus.security.TenantContext;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Seeds a new school's fee schedule with starter defaults (Registration + Term 1/2/3, from
 * {@link FeeSchedule}'s template values) so it has something to bill against immediately — a
 * starting point, not a lock-in: SUPERADMIN can add, edit or remove lines afterwards like any
 * other record. Mirrors {@link SchoolCurriculumService}'s seed-on-creation pattern exactly,
 * including the TenantContext borrow/restore so the new rows get stamped with the right
 * school_id.
 */
@Service
public class FeeScheduleSeedService {

    private final FeeScheduleLineRepository lines;

    public FeeScheduleSeedService(FeeScheduleLineRepository lines) {
        this.lines = lines;
    }

    public void seed(Long schoolId) {
        Long previous = TenantContext.currentSchoolId();
        TenantContext.set(schoolId);
        try {
            int order = 0;
            for (FeeSchedule.Line l : FeeSchedule.LINES) {
                FeeScheduleLine line = new FeeScheduleLine();
                line.setLabel(l.label());
                line.setTerm(l.term());
                line.setCategory(l.category().name());
                line.setAmount(l.amount());
                line.setAcademicYear(FeeSchedule.ACADEMIC_YEAR);
                line.setSortOrder(order++);
                lines.save(line);
            }
        } finally {
            TenantContext.set(previous);
        }
    }

    /**
     * Clones every fee schedule line from one school into another — used by "duplicate school"
     * (see SchoolController#duplicate) to copy a school's actual current schedule (which may
     * have long since diverged from the generic {@link #seed} starter, e.g. FAITH's per-class
     * installment lines) rather than reseeding the generic default.
     */
    public void duplicateFrom(Long sourceSchoolId, Long targetSchoolId) {
        Long previous = TenantContext.currentSchoolId();
        TenantContext.set(sourceSchoolId);
        List<FeeScheduleLine> sourceLines = lines.findAll();
        TenantContext.set(previous);

        TenantContext.set(targetSchoolId);
        try {
            for (FeeScheduleLine l : sourceLines) {
                FeeScheduleLine copy = new FeeScheduleLine();
                copy.setLabel(l.getLabel());
                copy.setTerm(l.getTerm());
                copy.setCategory(l.getCategory());
                copy.setAmount(l.getAmount());
                copy.setAcademicYear(l.getAcademicYear());
                copy.setSortOrder(l.getSortOrder());
                copy.setClassGroup(l.getClassGroup());
                copy.setDueDate(l.getDueDate());
                lines.save(copy);
            }
        } finally {
            TenantContext.set(previous);
        }
    }
}
