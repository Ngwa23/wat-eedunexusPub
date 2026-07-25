package com.wateedunexus.model;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * A recurring backup or restore job, SUPERADMIN-managed. Not a singleton — any number of these
 * can exist side by side (e.g. one "All Schools, Backup, Daily" plus per-school ones), each
 * independently enabled/disabled. scopeSchoolId null means "All Schools"; set means just that
 * one school (see DatabaseBackupService#createSchoolBackup/restoreSchool, which
 * BackupScheduleRunner calls into). Deliberately not tenant-owned itself — this row lives at
 * the platform level even when its scope is one school.
 */
@Entity
@Table(name = "backup_schedules")
public class BackupSchedule {

    public enum Action { BACKUP, RESTORE }
    public enum Frequency { DAILY, WEEKLY, MONTHLY }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "scope_school_id")
    private Long scopeSchoolId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Action action = Action.BACKUP;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Frequency frequency = Frequency.DAILY;

    @Column(nullable = false)
    private int hour = 2;

    @Column(nullable = false)
    private int minute = 0;

    /** 1 (Monday) .. 7 (Sunday), ISO-8601 — used only when frequency = WEEKLY. */
    @Column(name = "day_of_week")
    private Integer dayOfWeek;

    /** 1..28 — used only when frequency = MONTHLY (capped at 28 so every month has that day). */
    @Column(name = "day_of_month")
    private Integer dayOfMonth;

    @Column(nullable = false)
    private boolean enabled = false;

    @Column(name = "last_run_at")
    private Instant lastRunAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getScopeSchoolId() { return scopeSchoolId; }
    public void setScopeSchoolId(Long scopeSchoolId) { this.scopeSchoolId = scopeSchoolId; }
    public Action getAction() { return action; }
    public void setAction(Action action) { this.action = action; }
    public Frequency getFrequency() { return frequency; }
    public void setFrequency(Frequency frequency) { this.frequency = frequency; }
    public int getHour() { return hour; }
    public void setHour(int hour) { this.hour = hour; }
    public int getMinute() { return minute; }
    public void setMinute(int minute) { this.minute = minute; }
    public Integer getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(Integer dayOfWeek) { this.dayOfWeek = dayOfWeek; }
    public Integer getDayOfMonth() { return dayOfMonth; }
    public void setDayOfMonth(Integer dayOfMonth) { this.dayOfMonth = dayOfMonth; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public Instant getLastRunAt() { return lastRunAt; }
    public void setLastRunAt(Instant lastRunAt) { this.lastRunAt = lastRunAt; }
}
