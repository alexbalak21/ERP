package com.erp.platform;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

import static com.erp.platform.Names.*;

/** Dictionary API: tables, fields, objects. */
@RestController
@RequestMapping("/api/meta")
public class MetaController {

    private final JdbcTemplate jdbc;

    public MetaController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private List<Map<String, Object>> rows(String sql, Object... args) {
        return jdbc.queryForList(sql, args).stream().map(Names::camelKeys).toList();
    }

    private Map<String, Object> one(String sql, Object... args) {
        var r = rows(sql, args);
        if (r.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return r.get(0);
    }

    // ---------------------------------------------------------------- tables

    @GetMapping("/tables")
    public List<Map<String, Object>> tables() {
        return rows("SELECT * FROM meta_tables ORDER BY code");
    }

    @PostMapping("/tables")
    public Map<String, Object> createTable(@RequestBody Map<String, Object> b) {
        String code = code(b.get("code"), "Table");
        String lower = code.toLowerCase();
        if (lower.startsWith("meta_") || lower.startsWith("pg_") || lower.equals("flyway_schema_history"))
            throw new IllegalArgumentException("Reserved table name");
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO meta_tables(id, code, label, description) VALUES (?,?,?,?)",
                id, code, str(b.get("label")), str(b.get("description")));
        return one("SELECT * FROM meta_tables WHERE id=?", id);
    }

    @PutMapping("/tables/{id}")
    public Map<String, Object> updateTable(@PathVariable UUID id, @RequestBody Map<String, Object> b) {
        jdbc.update("UPDATE meta_tables SET label=?, description=?, updated_at=now() WHERE id=?",
                str(b.get("label")), str(b.get("description")), id);
        return one("SELECT * FROM meta_tables WHERE id=?", id);
    }

    @DeleteMapping("/tables/{id}")
    public void deleteTable(@PathVariable UUID id) {
        // Metadata only: a physical table that was already published is left untouched.
        jdbc.update("DELETE FROM meta_tables WHERE id=?", id);
    }

    // ---------------------------------------------------------------- fields

    @GetMapping("/fields")
    public List<Map<String, Object>> fields(@RequestParam(required = false) UUID tableId) {
        if (tableId == null) return rows("SELECT * FROM meta_fields ORDER BY table_id, seq");
        return rows("SELECT * FROM meta_fields WHERE table_id=? ORDER BY seq", tableId);
    }

    @PostMapping("/fields")
    public Map<String, Object> createField(@RequestBody Map<String, Object> b) {
        UUID tableId = UUID.fromString(String.valueOf(b.get("tableId")));
        String code = code(b.get("code"), "Field");
        if (RESERVED_COLUMNS.contains(code.toLowerCase()))
            throw new IllegalArgumentException("Field code is reserved (system column)");
        String type = str(b.get("fieldType"));
        if (type == null || !TYPES.contains(type))
            throw new IllegalArgumentException("Field type is required: " + TYPES);
        Integer len = b.get("fieldLength") == null || b.get("fieldLength").toString().isBlank()
                ? null : Integer.valueOf(b.get("fieldLength").toString());
        if (type.equals("STRING") && (len == null || len < 1 || len > 4000)) len = 50;
        boolean mandatory = Boolean.parseBoolean(String.valueOf(b.get("mandatory")));
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO meta_fields(id, table_id, code, label, field_type, field_length, mandatory) VALUES (?,?,?,?,?,?,?)",
                id, tableId, code, str(b.get("label")), type, len, mandatory);
        markDraft(tableId);
        return one("SELECT * FROM meta_fields WHERE id=?", id);
    }

    @DeleteMapping("/fields/{id}")
    public void deleteField(@PathVariable UUID id) {
        var tid = jdbc.queryForList("SELECT table_id FROM meta_fields WHERE id=?", UUID.class, id);
        jdbc.update("DELETE FROM meta_fields WHERE id=?", id);
        tid.forEach(this::markDraft);
    }

    private void markDraft(UUID tableId) {
        jdbc.update("UPDATE meta_tables SET publication_status='DRAFT', updated_at=now() WHERE id=?", tableId);
    }

    // ---------------------------------------------------------------- objects

    @GetMapping("/objects")
    public List<Map<String, Object>> objects() {
        return rows("""
                SELECT o.*, t.code AS table_code, t.publication_status
                FROM meta_objects o JOIN meta_tables t ON t.id = o.table_id ORDER BY o.code""");
    }

    @PostMapping("/objects")
    public Map<String, Object> createObject(@RequestBody Map<String, Object> b) {
        UUID id = UUID.randomUUID();
        UUID tableId = UUID.fromString(String.valueOf(b.get("tableId")));
        String group = str(b.get("menuGroup"));
        jdbc.update("INSERT INTO meta_objects(id, code, label, table_id, menu_group) VALUES (?,?,?,?,?)",
                id, code(b.get("code"), "Object"), str(b.get("label")), tableId,
                group == null || group.isBlank() ? "General" : group.trim());
        return one("SELECT * FROM meta_objects WHERE id=?", id);
    }

    @DeleteMapping("/objects/{id}")
    public void deleteObject(@PathVariable UUID id) {
        jdbc.update("DELETE FROM meta_objects WHERE id=?", id);
    }
}
