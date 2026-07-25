package com.wateedunexus.controller;

import com.wateedunexus.model.StoredBackup;
import com.wateedunexus.repository.StoredBackupRepository;
import com.wateedunexus.service.DatabaseBackupService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * SUPERADMIN-only database backup/restore — see DatabaseBackupService for how the backup
 * itself is built (pure JDBC, no pg_dump — the app container is distroless).
 *
 * Every backup/restore/delete here can act on the whole database OR a single school, never
 * mixing the two — a school-scoped restore is rejected outright if its own manifest doesn't
 * match the target school (see DatabaseBackupService#restoreSchool), which is what keeps
 * restoring or deleting one school from ever being able to touch another. Every destructive
 * call here takes an automatic safety snapshot first (scoped the same as the operation about
 * to run), so it's always recoverable from the backups list without needing a container
 * restart.
 */
@RestController
@RequestMapping("/api/backups")
@PreAuthorize("hasRole('SUPERADMIN')")
public class BackupController {

    private static final Logger log = LoggerFactory.getLogger(BackupController.class);

    private final DatabaseBackupService backupService;
    private final StoredBackupRepository storedBackupRepository;

    public BackupController(DatabaseBackupService backupService, StoredBackupRepository storedBackupRepository) {
        this.backupService = backupService;
        this.storedBackupRepository = storedBackupRepository;
    }

    @GetMapping
    public List<StoredBackup> list() {
        return storedBackupRepository.findAllByOrderByCreatedAtDesc();
    }

    /** Triggers a whole-database backup now; it's stored (not just returned), so it shows up
        in list() too. */
    @PostMapping
    public StoredBackup createNow() throws IOException {
        return backupService.createAndStore(StoredBackup.Kind.MANUAL);
    }

    /** Triggers a backup of just one school now. */
    @PostMapping("/schools/{schoolId}")
    public StoredBackup createSchoolBackupNow(@PathVariable Long schoolId) throws IOException {
        return backupService.createAndStore(StoredBackup.Kind.MANUAL, schoolId);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {
        StoredBackup backup = storedBackupRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found: " + id));
        byte[] content = backupService.readStoredFile(backup);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(backup.getFileName()).build().toString())
                .body(content);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        StoredBackup backup = storedBackupRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found: " + id));
        backupService.deleteStored(backup);
    }

    /**
     * Wipes and reloads from an uploaded backup file — the whole database if no schoolId is
     * given, or just that one school's data if it is (rejected if the file wasn't a backup of
     * that exact school). Always takes a pre-restore safety snapshot first (kind =
     * PRE_RESTORE_SAFETY, shown in list() like any other backup, scoped the same as this
     * restore) so this can be undone even if the upload turns out to be wrong.
     */
    @PostMapping("/restore")
    public Map<String, Object> restore(@RequestParam("file") MultipartFile file,
                                        @RequestParam(value = "schoolId", required = false) Long schoolId) throws IOException {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No file uploaded");
        }
        StoredBackup safety = backupService.createAndStore(StoredBackup.Kind.PRE_RESTORE_SAFETY, schoolId);
        log.warn("Restore requested (scope={}) — pre-restore safety snapshot saved as {}",
                schoolId == null ? "ALL" : "school " + schoolId, safety.getFileName());

        DatabaseBackupService.RestoreResult result;
        try {
            result = schoolId == null
                    ? backupService.restore(file.getInputStream())
                    : backupService.restoreSchool(file.getInputStream(), schoolId);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        log.warn("Restore completed — {} table(s), {} row(s) total", result.tables().size(), result.totalRows());
        return Map.of(
                "restoredTables", result.tables(),
                "totalRows", result.totalRows(),
                "safetySnapshotId", safety.getId(),
                "safetySnapshotFile", safety.getFileName()
        );
    }

    /** Restores from a backup already in the catalog (rather than a fresh upload) — whole-
        database or school-scoped is inferred from that backup's own recorded scope. Same
        safety-snapshot-first guarantee as the upload-based restore above. */
    @PostMapping("/{id}/restore")
    public Map<String, Object> restoreFromStored(@PathVariable Long id) throws IOException {
        StoredBackup backup = storedBackupRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found: " + id));
        byte[] content = backupService.readStoredFile(backup);
        Long schoolId = backup.getSchoolId();

        StoredBackup safety = backupService.createAndStore(StoredBackup.Kind.PRE_RESTORE_SAFETY, schoolId);
        log.warn("Restore from stored backup {} requested (scope={}) — safety snapshot saved as {}",
                id, schoolId == null ? "ALL" : "school " + schoolId, safety.getFileName());

        DatabaseBackupService.RestoreResult result;
        try {
            result = schoolId == null
                    ? backupService.restore(new ByteArrayInputStream(content))
                    : backupService.restoreSchool(new ByteArrayInputStream(content), schoolId);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        log.warn("Restore completed — {} table(s), {} row(s) total", result.tables().size(), result.totalRows());
        return Map.of(
                "restoredTables", result.tables(),
                "totalRows", result.totalRows(),
                "safetySnapshotId", safety.getId(),
                "safetySnapshotFile", safety.getFileName()
        );
    }

    /**
     * Permanently deletes every row belonging to one school — every tenant table plus the
     * school itself. Distinct from SchoolController's soft-delete/purge (which never touches a
     * school's other data). Always takes a PRE_DELETE_SAFETY snapshot first, so this remains
     * undoable via the normal restore-from-stored-backup flow even though it's a hard delete.
     */
    @DeleteMapping("/schools/{schoolId}")
    public Map<String, Object> deleteSchool(@PathVariable Long schoolId) throws IOException {
        StoredBackup safety = backupService.createAndStore(StoredBackup.Kind.PRE_DELETE_SAFETY, schoolId);
        log.warn("Deleting all data for school {} — safety snapshot saved as {}", schoolId, safety.getFileName());
        backupService.deleteSchoolCompletely(schoolId);
        log.warn("School {} data permanently deleted", schoolId);
        return Map.of("deleted", true, "schoolId", schoolId,
                "safetySnapshotId", safety.getId(), "safetySnapshotFile", safety.getFileName());
    }
}
