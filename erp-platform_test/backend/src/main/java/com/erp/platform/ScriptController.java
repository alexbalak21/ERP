package com.erp.platform;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

import static com.erp.platform.Names.str;

@RestController
public class ScriptController {

    private final JdbcTemplate jdbc;

    public ScriptController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private List<Map<String, Object>> rows(String sql, Object... args) {
        return jdbc.queryForList(sql, args).stream().map(Names::camelKeys).toList();
    }

    @GetMapping("/api/meta/script-events")
    public List<String> events() {
        return ScriptService.EVENTS;
    }

    @GetMapping("/api/meta/scripts")
    public List<Map<String, Object>> scripts() {
        return rows("SELECT * FROM meta_scripts ORDER BY code");
    }

    @PostMapping("/api/meta/scripts")
    public Map<String, Object> create(@RequestBody Map<String, Object> b) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO meta_scripts(id, code, label, source_code, active) VALUES (?,?,?,?,?)",
                id, Names.code(b.get("code"), "Script"), str(b.get("label")),
                b.get("sourceCode") == null ? "" : str(b.get("sourceCode")),
                !"false".equals(String.valueOf(b.get("active"))));
        return rows("SELECT * FROM meta_scripts WHERE id=?", id).get(0);
    }

    @PutMapping("/api/meta/scripts/{id}")
    public Map<String, Object> update(@PathVariable UUID id, @RequestBody Map<String, Object> b) {
        int n = jdbc.update("UPDATE meta_scripts SET label=?, source_code=?, active=?, updated_at=now() WHERE id=?",
                str(b.get("label")), b.get("sourceCode") == null ? "" : str(b.get("sourceCode")),
                !"false".equals(String.valueOf(b.get("active"))), id);
        if (n == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return rows("SELECT * FROM meta_scripts WHERE id=?", id).get(0);
    }

    @DeleteMapping("/api/meta/scripts/{id}")
    public void delete(@PathVariable UUID id) {
        jdbc.update("DELETE FROM meta_scripts WHERE id=?", id);
    }

    // bindings: script <-> object event
    @GetMapping("/api/meta/script-bindings")
    public List<Map<String, Object>> bindings() {
        return rows("""
                SELECT b.id, b.event, b.execution_order, b.active, o.code AS object_code, s.code AS script_code
                FROM meta_object_scripts b JOIN meta_objects o ON o.id = b.object_id JOIN meta_scripts s ON s.id = b.script_id
                ORDER BY o.code, b.event, b.execution_order""");
    }

    @PostMapping("/api/meta/script-bindings")
    public Map<String, Object> bind(@RequestBody Map<String, Object> b) {
        String event = str(b.get("event"));
        if (event == null || !ScriptService.EVENTS.contains(event)) throw new IllegalArgumentException("Unknown event");
        UUID id = UUID.randomUUID();
        int order = b.get("executionOrder") == null || b.get("executionOrder").toString().isBlank()
                ? 10 : Integer.parseInt(b.get("executionOrder").toString());
        jdbc.update("INSERT INTO meta_object_scripts(id, object_id, event, script_id, execution_order) VALUES (?,?,?,?,?)",
                id, UUID.fromString(String.valueOf(b.get("objectId"))), event,
                UUID.fromString(String.valueOf(b.get("scriptId"))), order);
        return Map.of("id", id);
    }

    @DeleteMapping("/api/meta/script-bindings/{id}")
    public void unbind(@PathVariable UUID id) {
        jdbc.update("DELETE FROM meta_object_scripts WHERE id=?", id);
    }

    @GetMapping("/api/runtime/script-history")
    public List<Map<String, Object>> history() {
        return rows("SELECT * FROM meta_script_history ORDER BY executed_at DESC LIMIT 100");
    }
}
