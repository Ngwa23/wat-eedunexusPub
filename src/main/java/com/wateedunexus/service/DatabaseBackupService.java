package com.wateedunexus.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.MapType;
import com.wateedunexus.config.CacheNames;
import com.wateedunexus.model.StoredBackup;
import com.wateedunexus.repository.StoredBackupRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import javax.sql.DataSource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Full-database AND per-school backup/restore, implemented in pure JDBC rather than shelling
 * out to pg_dump/pg_restore: the app container is distroless (no shell, no other binaries — see
 * Dockerfile), so there is nothing to shell out to. Every table's rows are dumped generically
 * as JSON (via JdbcTemplate#queryForList, which needs no per-entity mapping code and stays in
 * sync automatically as the schema evolves), bundled into one ZIP.
 *
 * Whole-database restore wipes and reloads every table from an uploaded backup of this same
 * format — a genuinely destructive operation. Per-school restore/delete instead scope every
 * operation with "WHERE school_id = ?", so another school's data is never touched — see
 * restoreSchool()/deleteSchoolCompletely(). Both are wrapped in a single transaction (so a
 * failure rolls back cleanly) and callers are expected to have already taken a pre-operation
 * safety snapshot (see BackupController).
 *
 * FK ordering: every table in this schema references (at most) `schools` — no table-to-table
 * FKs beyond that — so restoring `schools` first, then every other table in any order, always
 * satisfies foreign keys. Whole-database wiping uses TRUNCATE ... CASCADE, which handles
 * dependency order automatically; per-school wiping instead UPDATEs the `schools` row in place
 * (its id never disappears, so child rows' FKs stay valid) before touching any child table.
 */
@Service
public class DatabaseBackupService {

    private static final Logger log = LoggerFactory.getLogger(DatabaseBackupService.class);

    /** Bookkeeping tables — never part of a data backup/restore. flyway_schema_history is
        Flyway's own migration ledger; stored_backups/backup_schedules are the backup system's
        own operational metadata, not application data — including them would mean restoring
        an old backup also rewinds the *catalog of backups*, silently "losing track of" (though
        not deleting) every backup file created after that snapshot was taken. */
    private static final Set<String> EXCLUDED_TABLES = Set.of(
            "flyway_schema_history", "stored_backups", "backup_schedules", "backup_schedule");

    private final JdbcTemplate jdbc;
    private final DataSource dataSource;
    private final ObjectMapper objectMapper;
    private final StoredBackupRepository storedBackupRepository;
    private final Path backupDir;

    public DatabaseBackupService(JdbcTemplate jdbc, DataSource dataSource, ObjectMapper objectMapper,
                                  StoredBackupRepository storedBackupRepository,
                                  @Value("${app.backup-dir:/app/backups}") String backupDir) {
        this.jdbc = jdbc;
        this.dataSource = dataSource;
        this.objectMapper = objectMapper;
        this.storedBackupRepository = storedBackupRepository;
        this.backupDir = Path.of(backupDir);
    }

    /** Every backupable table, `schools` first (see class doc — satisfies every FK on restore). */
    public List<String> discoverTables() {
        List<String> tables = jdbc.queryForList(
                        "SELECT tablename FROM pg_tables WHERE schemaname = 'public' ORDER BY tablename", String.class)
                .stream().filter(t -> !EXCLUDED_TABLES.contains(t)).collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        tables.remove("schools");
        tables.add(0, "schools");
        return tables;
    }

    /** Subset of discoverTables() that actually carry a school_id column — every table a
        per-school backup/restore/delete can act on. `schools` itself is deliberately excluded
        here (it has `id`, not `school_id`) and handled separately by the methods below. This is
        detected dynamically (not a hardcoded list), so a future tenant table is automatically
        included and a future platform-level table (like landing_media) is automatically not. */
    public List<String> discoverTenantTables() {
        List<String> tenantTables = new ArrayList<>();
        for (String table : discoverTables()) {
            if (table.equals("schools")) continue;
            if (columnTypesOf(table).containsKey("school_id")) tenantTables.add(table);
        }
        return tenantTables;
    }

    /** Builds the whole-database backup ZIP (manifest.json + one <table>.json per table) and
        returns its bytes. */
    public byte[] createBackup() throws IOException {
        List<String> tables = discoverTables();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            Map<String, Object> manifest = new LinkedHashMap<>();
            manifest.put("app", "EEduNexus");
            manifest.put("createdAt", Instant.now().toString());
            manifest.put("scope", "ALL");
            manifest.put("tables", tables);
            writeEntry(zos, "manifest.json", objectMapper.writeValueAsBytes(manifest));

            for (String table : tables) {
                List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM " + quoteIdent(table));
                writeEntry(zos, table + ".json", objectMapper.writeValueAsBytes(rows));
                log.info("Backup: {} — {} row(s)", table, rows.size());
            }
        }
        return baos.toByteArray();
    }

    public record SchoolBackupResult(byte[] zip, String schoolCode, String schoolName, int tableCount) {}

    /** Builds a school-scoped backup ZIP: the school's own row from `schools`, plus every
        tenant table filtered to just that school's rows. Used by both the manual "Backup this
        school" action and scheduled per-school backups. */
    public SchoolBackupResult createSchoolBackup(Long schoolId) throws IOException {
        List<Map<String, Object>> schoolRows = jdbc.queryForList("SELECT * FROM schools WHERE id = ?", schoolId);
        if (schoolRows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "School not found: " + schoolId);
        }
        Map<String, Object> school = schoolRows.get(0);
        List<String> tenantTables = discoverTenantTables();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            Map<String, Object> manifest = new LinkedHashMap<>();
            manifest.put("app", "EEduNexus");
            manifest.put("createdAt", Instant.now().toString());
            manifest.put("scope", "SCHOOL");
            manifest.put("schoolId", schoolId);
            manifest.put("schoolCode", school.get("code"));
            manifest.put("schoolName", school.get("name"));
            manifest.put("tables", tenantTables);
            writeEntry(zos, "manifest.json", objectMapper.writeValueAsBytes(manifest));

            writeEntry(zos, "schools.json", objectMapper.writeValueAsBytes(List.of(school)));
            for (String table : tenantTables) {
                List<Map<String, Object>> rows = jdbc.queryForList(
                        "SELECT * FROM " + quoteIdent(table) + " WHERE school_id = ?", schoolId);
                writeEntry(zos, table + ".json", objectMapper.writeValueAsBytes(rows));
                log.info("School backup ({}): {} — {} row(s)", schoolId, table, rows.size());
            }
        }
        return new SchoolBackupResult(baos.toByteArray(), (String) school.get("code"),
                (String) school.get("name"), tenantTables.size() + 1);
    }

    private void writeEntry(ZipOutputStream zos, String name, byte[] content) throws IOException {
        zos.putNextEntry(new ZipEntry(name));
        zos.write(content);
        zos.closeEntry();
    }

    private static final DateTimeFormatter FILE_TS = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")
            .withZone(java.time.ZoneOffset.UTC);

    /** Whole-database convenience overload — today's default behavior. */
    public StoredBackup createAndStore(StoredBackup.Kind kind) throws IOException {
        return createAndStore(kind, null);
    }

    /** Builds a backup and persists it to the backup directory, cataloged in stored_backups.
        schoolId null = whole-database backup; set = school-scoped (see createSchoolBackup). */
    public StoredBackup createAndStore(StoredBackup.Kind kind, Long schoolId) throws IOException {
        byte[] zip;
        int tableCount;
        String schoolCode = null, schoolName = null;
        String scopeTag;
        if (schoolId == null) {
            zip = createBackup();
            tableCount = discoverTables().size();
            scopeTag = "all";
        } else {
            SchoolBackupResult result = createSchoolBackup(schoolId);
            zip = result.zip();
            tableCount = result.tableCount();
            schoolCode = result.schoolCode();
            schoolName = result.schoolName();
            // Named after the school itself (not just its numeric id) so every backup —
            // scheduled or manual — is identifiable at a glance in the backups folder and in
            // whatever filename the browser saves on download (see dashboard.js downloadBackupFile).
            scopeTag = "school-" + slugify(schoolName != null && !schoolName.isBlank() ? schoolName
                    : schoolCode != null && !schoolCode.isBlank() ? schoolCode : String.valueOf(schoolId));
        }
        String fileName = "backup-" + kind.name().toLowerCase() + "-" + scopeTag + "-" + FILE_TS.format(Instant.now()) + ".zip";
        try {
            Files.createDirectories(backupDir);
            Files.write(backupDir.resolve(fileName), zip);
        } catch (IOException e) {
            throw new IOException("Could not write backup to " + backupDir + ": " + e.getMessage(), e);
        }
        StoredBackup record = new StoredBackup();
        record.setFileName(fileName);
        record.setSizeBytes(zip.length);
        record.setKind(kind);
        record.setTableCount(tableCount);
        record.setSchoolId(schoolId);
        record.setSchoolName(schoolName);
        record.setSchoolCode(schoolCode);
        return storedBackupRepository.save(record);
    }

    public byte[] readStoredFile(StoredBackup backup) {
        try {
            return Files.readAllBytes(resolveSafely(backup.getFileName()));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Backup file is missing on disk: " + backup.getFileName());
        }
    }

    @Transactional
    public void deleteStored(StoredBackup backup) {
        try {
            Files.deleteIfExists(resolveSafely(backup.getFileName()));
        } catch (IOException e) {
            log.warn("Could not delete backup file {}: {}", backup.getFileName(), e.getMessage());
        }
        storedBackupRepository.delete(backup);
    }

    /** Resolves a catalog fileName to a path strictly inside backupDir — defends against a
        corrupted/tampered fileName ever escaping the backup directory via "../" traversal. */
    private Path resolveSafely(String fileName) {
        Path resolved = backupDir.resolve(fileName).normalize();
        if (!resolved.startsWith(backupDir)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid backup file name");
        }
        return resolved;
    }

    /**
     * Wipes every current table's data and reloads it from the given backup ZIP. Table and
     * column names found in the upload are validated against the database's actual current
     * schema before ever being interpolated into SQL — the one place this class doesn't use a
     * bound parameter, since JDBC has no placeholder syntax for identifiers, so this check is
     * what keeps a crafted backup file from being able to inject arbitrary SQL.
     */
    @Transactional
    @CacheEvict(cacheNames = { CacheNames.ENTITY_LISTS, CacheNames.STATS, CacheNames.REPORT_CARDS }, allEntries = true)
    public RestoreResult restore(InputStream zipInput) throws IOException {
        Set<String> knownTables = new HashSet<>(discoverTables());
        Map<String, List<Map<String, Object>>> dataByTable = new LinkedHashMap<>();

        MapType rowType = objectMapper.getTypeFactory()
                .constructMapType(LinkedHashMap.class, String.class, Object.class);
        try (ZipInputStream zis = new ZipInputStream(zipInput)) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                String name = entry.getName();
                if (!name.endsWith(".json") || name.equals("manifest.json")) continue;
                String table = name.substring(0, name.length() - ".json".length());
                if (!knownTables.contains(table)) {
                    throw new IllegalArgumentException("Backup references an unknown table: " + table);
                }
                byte[] content = zis.readAllBytes();
                List<Map<String, Object>> rows = objectMapper.readValue(content,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, rowType));
                dataByTable.put(table, rows);
            }
        }
        if (dataByTable.isEmpty()) {
            throw new IllegalArgumentException("No table data found in the uploaded file — is it a valid EEduNexus backup?");
        }

        // Restore order: schools first (everything else FKs to it), then whatever the backup
        // contained, in the same table order discoverTables() would produce today.
        List<String> restoreOrder = discoverTables().stream()
                .filter(dataByTable::containsKey).toList();

        Map<String, Map<String, String>> columnTypes = new HashMap<>();
        for (String table : restoreOrder) columnTypes.put(table, columnTypesOf(table));

        // TRUNCATE every table we're about to touch in one statement — CASCADE handles FK
        // dependency order automatically regardless of the order listed here.
        String truncateList = String.join(", ", restoreOrder.stream().map(this::quoteIdent).toList());
        jdbc.execute("TRUNCATE TABLE " + truncateList + " RESTART IDENTITY CASCADE");

        int totalRows = 0;
        for (String table : restoreOrder) {
            List<Map<String, Object>> rows = dataByTable.get(table);
            totalRows += insertRows(table, rows, columnTypes.get(table));
            resetIdentitySequence(table);
        }
        return new RestoreResult(restoreOrder, totalRows);
    }

    /**
     * Restores exactly one school's data from a school-scoped backup (see createSchoolBackup),
     * leaving every other school's data completely untouched. Rejects with
     * IllegalArgumentException (mapped to 400 by the controller) unless the backup's own
     * manifest was captured from targetSchoolId — this is what makes "restore one school
     * without damaging another" actually hold: it is impossible to restore school A's backup
     * into school B, or to run a whole-database backup through this path by mistake.
     */
    @Transactional
    @CacheEvict(cacheNames = { CacheNames.ENTITY_LISTS, CacheNames.STATS, CacheNames.REPORT_CARDS }, allEntries = true)
    public RestoreResult restoreSchool(InputStream zipInput, Long targetSchoolId) throws IOException {
        Map<String, Object> manifest = null;
        Map<String, List<Map<String, Object>>> dataByTable = new LinkedHashMap<>();
        List<Map<String, Object>> schoolRow = null;

        MapType rowType = objectMapper.getTypeFactory()
                .constructMapType(LinkedHashMap.class, String.class, Object.class);
        try (ZipInputStream zis = new ZipInputStream(zipInput)) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                String name = entry.getName();
                byte[] content = zis.readAllBytes();
                if (name.equals("manifest.json")) {
                    manifest = objectMapper.readValue(content, rowType);
                    continue;
                }
                if (!name.endsWith(".json")) continue;
                String table = name.substring(0, name.length() - ".json".length());
                List<Map<String, Object>> rows = objectMapper.readValue(content,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, rowType));
                if (table.equals("schools")) { schoolRow = rows; continue; }
                dataByTable.put(table, rows);
            }
        }

        if (manifest == null || !"SCHOOL".equals(manifest.get("scope"))) {
            throw new IllegalArgumentException(
                    "This is not a single-school backup — use the whole-database restore instead.");
        }
        Number manifestSchoolId = manifest.get("schoolId") instanceof Number n ? n : null;
        if (manifestSchoolId == null || manifestSchoolId.longValue() != targetSchoolId) {
            throw new IllegalArgumentException("This backup was taken from a different school (" +
                    manifest.getOrDefault("schoolName", manifest.get("schoolId")) +
                    ") — restoring it into another school is not allowed.");
        }
        if (schoolRow == null || schoolRow.isEmpty()) {
            throw new IllegalArgumentException("Backup is missing its school record.");
        }

        Set<String> knownTenantTables = new HashSet<>(discoverTenantTables());
        for (String table : dataByTable.keySet()) {
            if (!knownTenantTables.contains(table)) {
                throw new IllegalArgumentException("Backup references an unknown table: " + table);
            }
        }

        // 1) Update the school's own row in place — its id never disappears, so every child
        //    table's FK to it stays valid throughout step 2 below (see class doc: no
        //    table-to-table FKs beyond school_id -> schools.id).
        updateSchoolRow(schoolRow.get(0), targetSchoolId);

        // 2) Scoped wipe + reload of every tenant table in the backup. TRUNCATE can't be
        //    row-filtered, so this uses DELETE ... WHERE school_id = ? instead.
        int totalRows = 0;
        List<String> restoreOrder = dataByTable.keySet().stream().sorted().toList();
        for (String table : restoreOrder) {
            Map<String, String> columnTypes = columnTypesOf(table);
            jdbc.update("DELETE FROM " + quoteIdent(table) + " WHERE school_id = ?", targetSchoolId);
            totalRows += insertRows(table, dataByTable.get(table), columnTypes);
            resetIdentitySequence(table);
        }
        return new RestoreResult(restoreOrder, totalRows);
    }

    private void updateSchoolRow(Map<String, Object> row, Long targetSchoolId) {
        Map<String, String> columnTypes = columnTypesOf("schools");
        List<String> columns = new ArrayList<>(row.keySet());
        columns.remove("id"); // never overwritten — it's how the target school was matched
        for (String col : columns) {
            if (!columnTypes.containsKey(col)) {
                throw new IllegalArgumentException("Backup references an unknown column: schools." + col);
            }
        }
        String setClause = String.join(", ", columns.stream()
                .map(c -> quoteIdent(c) + " = ?::" + columnTypes.get(c)).toList());
        Object[] args = new Object[columns.size() + 1];
        for (int i = 0; i < columns.size(); i++) {
            Object v = row.get(columns.get(i));
            args[i] = v == null ? null : String.valueOf(v);
        }
        args[columns.size()] = targetSchoolId;
        jdbc.update("UPDATE schools SET " + setClause + " WHERE id = ?", args);
    }

    /**
     * Permanently deletes every row belonging to one school — every tenant table plus the
     * `schools` row itself. Callers are expected to have already taken a PRE_DELETE_SAFETY
     * snapshot first (see BackupController), so this is always undoable via the normal
     * restore-from-stored-backup flow even though it's a hard delete. Distinct from
     * SchoolController's existing soft-delete/purge, which only ever removes the `schools` row
     * and leaves the rest of that school's data as permanently orphaned rows — this is the
     * genuinely cascading delete.
     */
    @Transactional
    @CacheEvict(cacheNames = { CacheNames.ENTITY_LISTS, CacheNames.STATS, CacheNames.REPORT_CARDS }, allEntries = true)
    public void deleteSchoolCompletely(Long schoolId) {
        if (!jdbc.queryForList("SELECT id FROM schools WHERE id = ?", schoolId).isEmpty()) {
            for (String table : discoverTenantTables()) {
                jdbc.update("DELETE FROM " + quoteIdent(table) + " WHERE school_id = ?", schoolId);
            }
        }
        jdbc.update("DELETE FROM schools WHERE id = ?", schoolId);
    }

    /**
     * Inserting rows with their original explicit "id" values does NOT advance that column's
     * identity sequence — TRUNCATE ... RESTART IDENTITY leaves it at 1, so without this the
     * very next row the app inserts normally (no explicit id) collides with a restored id. Also
     * used after a scoped (non-TRUNCATE) restore to keep the sequence in sync with whatever the
     * table's current global MAX(id) is, which is correct regardless of scope. A no-op for
     * tables with no "id" identity column.
     */
    private void resetIdentitySequence(String table) {
        jdbc.execute("DO $$ DECLARE seq text; BEGIN " +
                "seq := pg_get_serial_sequence('" + quoteIdent(table) + "', 'id'); " +
                "IF seq IS NOT NULL THEN " +
                "  PERFORM setval(seq, COALESCE((SELECT MAX(id) FROM " + quoteIdent(table) + "), 1), " +
                "                 (SELECT MAX(id) FROM " + quoteIdent(table) + ") IS NOT NULL); " +
                "END IF; " +
                "END $$;");
    }

    private int insertRows(String table, List<Map<String, Object>> rows, Map<String, String> columnTypes) {
        if (rows.isEmpty()) return 0;
        // Column set/order is taken from the first row and re-validated per row below; every
        // row in a table dump has the same shape (it came from one SELECT *), so this is safe.
        List<String> columns = new ArrayList<>(rows.get(0).keySet());
        for (String col : columns) {
            if (!columnTypes.containsKey(col)) {
                throw new IllegalArgumentException("Backup references an unknown column: " + table + "." + col);
            }
        }
        String columnList = String.join(", ", columns.stream().map(this::quoteIdent).toList());
        String placeholders = String.join(", ", columns.stream()
                .map(c -> "?::" + columnTypes.get(c)).toList());
        String sql = "INSERT INTO " + quoteIdent(table) + " (" + columnList + ") VALUES (" + placeholders + ")";

        List<Object[]> batchArgs = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            Object[] args = new Object[columns.size()];
            for (int i = 0; i < columns.size(); i++) {
                Object v = row.get(columns.get(i));
                args[i] = v == null ? null : String.valueOf(v);
            }
            batchArgs.add(args);
        }
        jdbc.batchUpdate(sql, batchArgs);
        log.info("Restore: {} — {} row(s)", table, rows.size());
        return rows.size();
    }

    /** serial/bigserial/smallserial are DDL-time shorthand, not real castable Postgres types —
        the JDBC driver's DatabaseMetaData nonetheless reports them as a column's TYPE_NAME for
        any column it detects as sequence-backed (an identity/auto-increment "id" column, which
        is every table's primary key in this schema), so "?::bigserial" fails with "type
        bigserial does not exist". Normalized to the real underlying type before ever being used
        in a cast. */
    private static final Map<String, String> SERIAL_TYPE_ALIASES = Map.of(
            "serial", "int4", "bigserial", "int8", "smallserial", "int2");

    /** column name -> Postgres type name, used to build the "?::type" casts restore relies on. */
    private Map<String, String> columnTypesOf(String table) {
        Map<String, String> types = new LinkedHashMap<>();
        try (Connection c = dataSource.getConnection()) {
            DatabaseMetaData meta = c.getMetaData();
            try (ResultSet rs = meta.getColumns(null, "public", table, null)) {
                while (rs.next()) {
                    String typeName = rs.getString("TYPE_NAME");
                    types.put(rs.getString("COLUMN_NAME"), SERIAL_TYPE_ALIASES.getOrDefault(typeName, typeName));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not read column metadata for " + table, e);
        }
        return types;
    }

    private String quoteIdent(String identifier) {
        return "\"" + identifier.replace("\"", "\"\"") + "\"";
    }

    /** Filesystem-safe, human-readable slug for a backup filename — e.g. "Faith Baptist Nursery
        and Primary School" -> "faith-baptist-nursery-and-primary-school". */
    private String slugify(String label) {
        String slug = label.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-+|-+$)", "");
        if (slug.length() > 50) slug = slug.substring(0, 50);
        return slug.isBlank() ? "school" : slug;
    }

    public record RestoreResult(List<String> tables, int totalRows) {}
}
