package com.wateedunexus.model;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Catalog row for a backup file on disk at /app/backups (see DatabaseBackupService). Not
 * tenant-owned — backups span every school, so this is platform-level bookkeeping, visible
 * only to SUPERADMIN (see BackupController).
 *
 * schoolId/schoolName/schoolCode are null for a whole-database backup, set for a school-scoped
 * one (see DatabaseBackupService#createSchoolBackup) — captured as a snapshot at backup time
 * (not a live FK) so a backup stays listed and downloadable even after the school it came from
 * is later renamed or deleted.
 */
@Entity
@Table(name = "stored_backups")
public class StoredBackup {

    public enum Kind { MANUAL, SCHEDULED, PRE_RESTORE_SAFETY, PRE_DELETE_SAFETY }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "file_name", nullable = false, unique = true)
    private String fileName;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Kind kind = Kind.MANUAL;

    @Column(name = "table_count")
    private Integer tableCount;

    @Column(name = "school_id")
    private Long schoolId;

    @Column(name = "school_name")
    private String schoolName;

    @Column(name = "school_code")
    private String schoolCode;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public long getSizeBytes() { return sizeBytes; }
    public void setSizeBytes(long sizeBytes) { this.sizeBytes = sizeBytes; }
    public Kind getKind() { return kind; }
    public void setKind(Kind kind) { this.kind = kind; }
    public Integer getTableCount() { return tableCount; }
    public void setTableCount(Integer tableCount) { this.tableCount = tableCount; }
    public Long getSchoolId() { return schoolId; }
    public void setSchoolId(Long schoolId) { this.schoolId = schoolId; }
    public String getSchoolName() { return schoolName; }
    public void setSchoolName(String schoolName) { this.schoolName = schoolName; }
    public String getSchoolCode() { return schoolCode; }
    public void setSchoolCode(String schoolCode) { this.schoolCode = schoolCode; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
