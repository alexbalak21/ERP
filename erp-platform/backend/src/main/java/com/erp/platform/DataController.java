package com.erp.platform;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static com.erp.platform.Names.physical;

/** Runtime: generic CRUD over any published object. No entity, repository or controller per table. */
@RestController
public class DataController {

    record Fld(String code, String col, String label, String type, Integer len, boolean mandatory) {}
    record Def(String code, String label, String table, List<Fld> fields) {}

    private final JdbcTemplate jdbc;
    private final ScriptService scripts;

    public DataController(JdbcTemplate jdbc, ScriptService scripts) {
        this.jdbc = jdbc;
        this.scripts = scripts;
    }

    // ------------------------------------------------------------ metadata resolver

    private Def def(String objectCode) {
        var o = jdbc.queryForList("""
                SELECT o.label, t.id, t.code, t.publication_status
                FROM meta_objects o JOIN meta_tables t ON t.id = o.table_id WHERE o.code = ?""",
                objectCode.toUpperCase());
        if (o.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown object " + objectCode);
        var r = o.get(0);
        if (!"PUBLISHED".equals(r.get("publication_status")))
            throw new IllegalStateException("Object " + objectCode + " is not published (publish it again after changes)");
        List<Fld> fields = jdbc.queryForList(
                "SELECT code, label, field_type, field_length, mandatory FROM meta_fields WHERE table_id=? ORDER BY seq",
                r.get("id")).stream().map(f -> new Fld(
                (String) f.get("code"), ((String) f.get("code")).toLowerCase(),
                f.get("label") == null ? (String) f.get("code") : (String) f.get("label"),
                (String) f.get("field_type"), (Integer) f.get("field_length"), (Boolean) f.get("mandatory"))).toList();
        return new Def(objectCode.toUpperCase(), (String) r.get("label"), ((String) r.get("code")).toLowerCase(), fields);
    }

    @GetMapping("/api/runtime/object/{code}")
    public Map<String, Object> describe(@PathVariable String code) {
        Def d = def(code);
        List<Map<String, Object>> fs = d.fields().stream().map(f -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("code", f.code());
            m.put("label", f.label());
            m.put("type", f.type());
            m.put("length", f.len());
            m.put("mandatory", f.mandatory());
            return m;
        }).toList();
        return Map.of("object", d.code(), "label", d.label() == null ? d.code() : d.label(), "fields", fs);
    }

    @GetMapping("/api/runtime/menu")
    public List<Map<String, Object>> menu() {
        var rows = jdbc.queryForList("""
                SELECT o.code, o.label, o.menu_group FROM meta_objects o
                JOIN meta_tables t ON t.id = o.table_id
                WHERE t.publication_status = 'PUBLISHED' ORDER BY o.menu_group, o.label""");
        Map<String, List<Map<String, Object>>> groups = new LinkedHashMap<>();
        for (var r : rows) {
            groups.computeIfAbsent((String) r.get("menu_group"), k -> new ArrayList<>())
                    .add(Map.of("code", r.get("code"), "label", r.get("label") == null ? r.get("code") : r.get("label")));
        }
        List<Map<String, Object>> out = new ArrayList<>();
        groups.forEach((g, items) -> out.add(Map.of("group", g, "items", items)));
        return out;
    }

    // ------------------------------------------------------------ read

    private Map<String, Object> toJson(Def d, Map<String, Object> row) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", row.get("id"));
        for (Fld f : d.fields()) out.put(f.code(), row.get(f.col()));
        out.put("createdAt", row.get("created_at"));
        out.put("updatedAt", row.get("updated_at"));
        return out;
    }

    @GetMapping("/api/data/{object}")
    public List<Map<String, Object>> list(@PathVariable("object") String object,
                                          @RequestParam(required = false) String search) {
        Def d = def(object);
        StringBuilder sql = new StringBuilder("SELECT * FROM " + physical(d.table()));
        List<Object> args = new ArrayList<>();
        if (search != null && !search.isBlank()) {
            List<String> conds = new ArrayList<>();
            for (Fld f : d.fields()) {
                if (f.type().equals("STRING") || f.type().equals("TEXT")) {
                    conds.add(physical(f.col()) + " ILIKE ?");
                    args.add("%" + search.trim() + "%");
                }
            }
            if (!conds.isEmpty()) sql.append(" WHERE ").append(String.join(" OR ", conds));
        }
        sql.append(" ORDER BY created_at DESC LIMIT 500");
        return jdbc.queryForList(sql.toString(), args.toArray()).stream().map(r -> toJson(d, r)).toList();
    }

    @GetMapping("/api/data/{object}/{id}")
    public Map<String, Object> get(@PathVariable("object") String object, @PathVariable UUID id) {
        Def d = def(object);
        var rows = jdbc.queryForList("SELECT * FROM " + physical(d.table()) + " WHERE id=?", id);
        if (rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return toJson(d, rows.get(0));
    }

    // ------------------------------------------------------------ write

    /** Validates and converts the payload. Only keys present are returned (partial update friendly). */
    private LinkedHashMap<String, Object> validate(Def d, Map<String, Object> body, boolean create) {
        LinkedHashMap<String, Object> out = new LinkedHashMap<>();
        for (Fld f : d.fields()) {
            boolean present = body.containsKey(f.code());
            Object raw = body.get(f.code());
            boolean blank = raw == null || raw.toString().isBlank();
            if (f.mandatory() && (create || present) && blank)
                throw new IllegalArgumentException("Field " + f.code() + " is required");
            if (!present) continue;
            if (blank) { out.put(f.col(), null); continue; }
            if (f.type().equals("STRING") && f.len() != null && raw.toString().length() > f.len())
                throw new IllegalArgumentException("Maximum length exceeded for " + f.code() + " (" + f.len() + ")");
            out.put(f.col(), convert(f, raw));
        }
        return out;
    }

    private Object convert(Fld f, Object raw) {
        String s = raw.toString().trim();
        try {
            return switch (f.type()) {
                case "INTEGER" -> Long.parseLong(s);
                case "DECIMAL" -> new BigDecimal(s);
                case "BOOLEAN" -> Boolean.parseBoolean(s);
                case "DATE" -> Date.valueOf(LocalDate.parse(s.length() > 10 ? s.substring(0, 10) : s));
                case "DATETIME" -> Timestamp.valueOf(LocalDateTime.parse(s.replace("Z", "")));
                default -> raw.toString();
            };
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Invalid value for " + f.code() + " (" + f.type() + "): " + s);
        }
    }

    @PostMapping("/api/data/{object}")
    public Map<String, Object> create(@PathVariable("object") String object, @RequestBody Map<String, Object> body) {
        Def d = def(object);
        Map<String, Object> rec = new LinkedHashMap<>(body);
        scripts.run(d.code(), "BEFORE_CREATE", "CREATE", rec, true);
        var vals = validate(d, rec, true);
        UUID id = UUID.randomUUID();
        List<String> cols = new ArrayList<>(List.of("id", "created_by", "updated_by"));
        List<Object> args = new ArrayList<>(List.of(id, "system", "system"));
        vals.forEach((c, v) -> { cols.add(c); args.add(v); });
        String sql = "INSERT INTO " + physical(d.table()) + " (" + String.join(",", cols.stream().map(DataController::q).toList())
                + ") VALUES (" + String.join(",", Collections.nCopies(cols.size(), "?")) + ")";
        jdbc.update(sql, args.toArray());
        Map<String, Object> saved = get(object, id);
        scripts.run(d.code(), "AFTER_CREATE", "CREATE", new LinkedHashMap<>(saved), false);
        return saved;
    }

    @PutMapping("/api/data/{object}/{id}")
    public Map<String, Object> update(@PathVariable("object") String object, @PathVariable UUID id,
                                      @RequestBody Map<String, Object> body) {
        Def d = def(object);
        Map<String, Object> rec = new LinkedHashMap<>(body);
        rec.put("id", id);
        scripts.run(d.code(), "BEFORE_UPDATE", "UPDATE", rec, true);
        var vals = validate(d, rec, false);
        List<String> sets = new ArrayList<>(List.of("updated_at = now()", "updated_by = ?"));
        List<Object> args = new ArrayList<>(List.of("system"));
        vals.forEach((c, v) -> { sets.add(q(c) + " = ?"); args.add(v); });
        args.add(id);
        int n = jdbc.update("UPDATE " + physical(d.table()) + " SET " + String.join(", ", sets) + " WHERE id = ?", args.toArray());
        if (n == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        Map<String, Object> saved = get(object, id);
        scripts.run(d.code(), "AFTER_UPDATE", "UPDATE", new LinkedHashMap<>(saved), false);
        return saved;
    }

    @DeleteMapping("/api/data/{object}/{id}")
    public void delete(@PathVariable("object") String object, @PathVariable UUID id) {
        Def d = def(object);
        Map<String, Object> existing = new LinkedHashMap<>(get(object, id));
        scripts.run(d.code(), "BEFORE_DELETE", "DELETE", existing, true);
        int n = jdbc.update("DELETE FROM " + physical(d.table()) + " WHERE id = ?", id);
        if (n == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        scripts.run(d.code(), "AFTER_DELETE", "DELETE", existing, false);
    }

    private static String q(String col) {
        return "\"" + col + "\"";
    }
}
