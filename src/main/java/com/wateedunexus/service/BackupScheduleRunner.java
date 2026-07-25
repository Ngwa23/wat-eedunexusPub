package com.wateedunexus.service;

import com.wateedunexus.model.BackupSchedule;
import com.wateedunexus.model.StoredBackup;
import com.wateedunexus.repository.BackupScheduleRepository;
import com.wateedunexus.repository.StoredBackupRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Checks every 15 minutes whether any configured schedule (see BackupSchedule) is due and runs
 * it if so — a coarse poll rather than dynamically rescheduling on every config change; 15
 * minutes of slack is negligible against schedules measured in days/weeks/months. Each schedule
 * independently backs up or restores either the whole database or one school (see
 * DatabaseBackupService).
 *
 * A RESTORE schedule always takes a fresh safety snapshot of its own scope immediately before
 * restoring — the same rule every other restore path in this app follows — so even a fully
 * unattended scheduled restore is always undoable from the backups list.
 */
@Component
public class BackupScheduleRunner {

    private static final Logger log = LoggerFactory.getLogger(BackupScheduleRunner.class);

    /** How many SCHEDULED backups to keep per scope before pruning the oldest —
        MANUAL/PRE_RESTORE_SAFETY/PRE_DELETE_SAFETY backups are never auto-pruned. */
    private static final int KEEP_SCHEDULED_PER_SCOPE = 10;

    private final BackupScheduleRepository scheduleRepository;
    private final StoredBackupRepository storedBackupRepository;
    private final DatabaseBackupService backupService;

    public BackupScheduleRunner(BackupScheduleRepository scheduleRepository,
                                 StoredBackupRepository storedBackupRepository,
                                 DatabaseBackupService backupService) {
        this.scheduleRepository = scheduleRepository;
        this.storedBackupRepository = storedBackupRepository;
        this.backupService = backupService;
    }

    @Scheduled(fixedRate = 15, timeUnit = java.util.concurrent.TimeUnit.MINUTES)
    public void tick() {
        Instant now = Instant.now();
        for (BackupSchedule schedule : scheduleRepository.findAll()) {
            if (!schedule.isEnabled()) continue;
            Instant due = nextTriggerAfter(schedule, schedule.getLastRunAt() == null ? Instant.EPOCH : schedule.getLastRunAt());
            if (now.isBefore(due)) continue;

            try {
                if (schedule.getAction() == BackupSchedule.Action.BACKUP) {
                    runBackup(schedule);
                } else {
                    runRestore(schedule);
                }
                schedule.setLastRunAt(now);
                scheduleRepository.save(schedule);
            } catch (Exception e) {
                log.error("Scheduled {} failed for schedule {} (scope={}): {}",
                        schedule.getAction(), schedule.getId(), scopeLabel(schedule), e.getMessage(), e);
            }
        }
    }

    private void runBackup(BackupSchedule schedule) throws Exception {
        backupService.createAndStore(StoredBackup.Kind.SCHEDULED, schedule.getScopeSchoolId());
        prune(schedule.getScopeSchoolId());
        log.info("Scheduled backup completed (scope={})", scopeLabel(schedule));
    }

    private void runRestore(BackupSchedule schedule) throws Exception {
        Long scope = schedule.getScopeSchoolId();
        Optional<StoredBackup> latest = storedBackupRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(b -> b.getKind() == StoredBackup.Kind.MANUAL || b.getKind() == StoredBackup.Kind.SCHEDULED)
                .filter(b -> Objects.equals(b.getSchoolId(), scope))
                .findFirst();
        if (latest.isEmpty()) {
            log.warn("Scheduled restore for schedule {} (scope={}) skipped — no backup exists for this scope yet",
                    schedule.getId(), scopeLabel(schedule));
            return;
        }
        StoredBackup source = latest.get();
        byte[] content = backupService.readStoredFile(source);

        StoredBackup safety = backupService.createAndStore(StoredBackup.Kind.PRE_RESTORE_SAFETY, scope);
        log.warn("Scheduled restore starting (scope={}) from backup {} — safety snapshot saved as {}",
                scopeLabel(schedule), source.getFileName(), safety.getFileName());

        if (scope == null) {
            backupService.restore(new ByteArrayInputStream(content));
        } else {
            backupService.restoreSchool(new ByteArrayInputStream(content), scope);
        }
        log.warn("Scheduled restore completed (scope={})", scopeLabel(schedule));
    }

    private void prune(Long scope) {
        List<StoredBackup> scheduled = storedBackupRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(b -> b.getKind() == StoredBackup.Kind.SCHEDULED)
                .filter(b -> Objects.equals(b.getSchoolId(), scope))
                .toList();
        for (int i = KEEP_SCHEDULED_PER_SCOPE; i < scheduled.size(); i++) {
            backupService.deleteStored(scheduled.get(i));
        }
    }

    private String scopeLabel(BackupSchedule s) {
        return s.getScopeSchoolId() == null ? "ALL" : "school " + s.getScopeSchoolId();
    }

    /** Computes the next time this schedule should fire, strictly after `after`. Package-visible
        (not private) so it can be unit-tested directly without going through the full poll loop. */
    static Instant nextTriggerAfter(BackupSchedule s, Instant after) {
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime afterLdt = LocalDateTime.ofInstant(after, zone);
        LocalDateTime candidate;
        switch (s.getFrequency()) {
            case WEEKLY -> {
                int targetDow = s.getDayOfWeek() == null ? 1 : s.getDayOfWeek();
                candidate = afterLdt.toLocalDate().atTime(s.getHour(), s.getMinute());
                int currentDow = candidate.getDayOfWeek().getValue();
                candidate = candidate.plusDays((targetDow - currentDow + 7) % 7);
                if (!candidate.isAfter(afterLdt)) candidate = candidate.plusDays(7);
            }
            case MONTHLY -> {
                int targetDom = s.getDayOfMonth() == null ? 1 : s.getDayOfMonth();
                LocalDate thisMonth = afterLdt.toLocalDate()
                        .withDayOfMonth(Math.min(targetDom, afterLdt.toLocalDate().lengthOfMonth()));
                candidate = thisMonth.atTime(s.getHour(), s.getMinute());
                if (!candidate.isAfter(afterLdt)) {
                    LocalDate nextMonth = afterLdt.toLocalDate().plusMonths(1);
                    nextMonth = nextMonth.withDayOfMonth(Math.min(targetDom, nextMonth.lengthOfMonth()));
                    candidate = nextMonth.atTime(s.getHour(), s.getMinute());
                }
            }
            default -> { // DAILY
                candidate = afterLdt.toLocalDate().atTime(s.getHour(), s.getMinute());
                if (!candidate.isAfter(afterLdt)) candidate = candidate.plusDays(1);
            }
        }
        return candidate.atZone(zone).toInstant();
    }
}
