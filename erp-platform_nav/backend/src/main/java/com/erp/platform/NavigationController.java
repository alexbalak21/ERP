package com.erp.platform;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

import static com.erp.platform.Names.str;

/** Modules, functions, menu, favorites, recent functions, global search. */
@RestController
public class NavigationController {

    /** Until authentication exists (week 9) every action is done by this user. */
    static final String USER = "SYSTEM";

    private final JdbcTemplate jdbc;

    public NavigationController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private List<Map<String, Object>> rows(String sql, Object... args) {
        return jdbc.queryForList(sql, args).stream().map(Names::camelKeys).toList();
    }

    // ------------------------------------------------------------ modules

    @GetMapping("/api/meta/modules")
    public List<Map<String, Object>> modules() {
        return rows("SELECT * FROM meta_modules ORDER BY display_order, code");
    }

    @PostMapping("/api/meta/modules")
    public Map<String, Object> createModule(@RequestBody Map<String, Object> b) {
        String code = Names.code(b.get("code"), "Module");
        if (code.length() > 20) throw new IllegalArgumentException("Module code max 20 characters");
        UUID id = UUID.randomUUID();
        int order = b.get("displayOrder") == null || b.get("displayOrder").toString().isBlank()
                ? 100 : Integer.parseInt(b.get("displayOrder").toString());
        jdbc.update("INSERT INTO meta_modules(id, code, label, icon, display_order) VALUES (?,?,?,?,?)",
                id, code, str(b.get("label")), str(b.get("icon")), order);
        return rows("SELECT * FROM meta_modules WHERE id=?", id).get(0);
    }

    @DeleteMapping("/api/meta/modules/{id}")
    public void deleteModule(@PathVariable UUID id) {
        jdbc.update("DELETE FROM meta_modules WHERE id=?", id);
    }

    // ------------------------------------------------------------ functions

    @GetMapping("/api/meta/functions")
    public List<Map<String, Object>> functions() {
        return rows("""
                SELECT f.id, f.code, f.label, f.active, o.code AS object_code, m.code AS module_code
                FROM meta_functions f JOIN meta_objects o ON o.id = f.object_id
                LEFT JOIN meta_modules m ON m.id = f.module_id ORDER BY m.code, f.code""");
    }

    @PostMapping("/api/meta/functions")
    public Map<String, Object> createFunction(@RequestBody Map<String, Object> b) {
        UUID id = UUID.randomUUID();
        String mid = str(b.get("moduleId"));
        jdbc.update("INSERT INTO meta_functions(id, code, label, object_id, module_id) VALUES (?,?,?,?,?)",
                id, Names.code(b.get("code"), "Function"), str(b.get("label")),
                UUID.fromString(String.valueOf(b.get("objectId"))),
                mid == null || mid.isBlank() ? null : UUID.fromString(mid));
        return Map.of("id", id);
    }

    @DeleteMapping("/api/meta/functions/{id}")
    public void deleteFunction(@PathVariable UUID id) {
        jdbc.update("DELETE FROM meta_functions WHERE id=?", id);
    }

    // ------------------------------------------------------------ runtime navigation

    /** Module -> function tree; only active functions whose object table is published. */
    @GetMapping("/api/runtime/menu")
    public List<Map<String, Object>> menu() {
        var rs = jdbc.queryForList("""
                SELECT COALESCE(m.label, m.code, 'Other') AS mlabel, f.code AS fcode,
                       COALESCE(f.label, f.code) AS flabel, o.code AS ocode
                FROM meta_functions f
                JOIN meta_objects o ON o.id = f.object_id
                JOIN meta_tables t ON t.id = o.table_id
                LEFT JOIN meta_modules m ON m.id = f.module_id
                WHERE f.active AND t.publication_status = 'PUBLISHED'
                ORDER BY COALESCE(m.display_order, 1000), mlabel, flabel""");
        Map<String, List<Map<String, Object>>> groups = new LinkedHashMap<>();
        for (var r : rs) {
            groups.computeIfAbsent((String) r.get("mlabel"), k -> new ArrayList<>())
                    .add(Map.of("code", r.get("fcode"), "label", r.get("flabel"), "object", r.get("ocode")));
        }
        List<Map<String, Object>> out = new ArrayList<>();
        groups.forEach((g, items) -> out.add(Map.of("group", g, "items", items)));
        return out;
    }

    /** Resolves a function to its object and records the access. */
    @GetMapping("/api/runtime/function/{code}")
    public Map<String, Object> open(@PathVariable String code) {
        var r = jdbc.queryForList("""
                SELECT f.code, COALESCE(f.label, f.code) AS label, o.code AS object
                FROM meta_functions f JOIN meta_objects o ON o.id = f.object_id
                WHERE f.code = ? AND f.active""", code.toUpperCase());
        if (r.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown function " + code);
        jdbc.update("""
                INSERT INTO recent_functions(user_code, function_code, last_access) VALUES (?,?,now())
                ON CONFLICT (user_code, function_code) DO UPDATE SET last_access = now()""", USER, r.get(0).get("code"));
        return r.get(0);
    }

    @GetMapping("/api/runtime/recent")
    public List<Map<String, Object>> recent() {
        return rows("""
                SELECT f.code, COALESCE(f.label, f.code) AS label, o.code AS object
                FROM recent_functions r JOIN meta_functions f ON f.code = r.function_code
                JOIN meta_objects o ON o.id = f.object_id
                WHERE r.user_code = ? ORDER BY r.last_access DESC LIMIT 6""", USER);
    }

    @GetMapping("/api/runtime/favorites")
    public List<Map<String, Object>> favorites() {
        return rows("""
                SELECT f.code, COALESCE(f.label, f.code) AS label, o.code AS object
                FROM favorite_functions v JOIN meta_functions f ON f.code = v.function_code
                JOIN meta_objects o ON o.id = f.object_id
                WHERE v.user_code = ? ORDER BY label""", USER);
    }

    @PostMapping("/api/runtime/favorites/{code}")
    public void addFavorite(@PathVariable String code) {
        jdbc.update("INSERT INTO favorite_functions(user_code, function_code) VALUES (?,?) ON CONFLICT DO NOTHING",
                USER, code.toUpperCase());
    }

    @DeleteMapping("/api/runtime/favorites/{code}")
    public void removeFavorite(@PathVariable String code) {
        jdbc.update("DELETE FROM favorite_functions WHERE user_code=? AND function_code=?", USER, code.toUpperCase());
    }

    @GetMapping("/api/search")
    public List<Map<String, Object>> search(@RequestParam String query) {
        String q = "%" + query.trim() + "%";
        return rows("""
                SELECT 'FUNCTION' AS type, f.code, COALESCE(f.label, f.code) AS label
                FROM meta_functions f JOIN meta_objects o ON o.id = f.object_id
                JOIN meta_tables t ON t.id = o.table_id
                WHERE f.active AND t.publication_status = 'PUBLISHED'
                  AND (f.code ILIKE ? OR f.label ILIKE ? OR o.code ILIKE ?)
                ORDER BY label LIMIT 15""", q, q, q);
    }
}
