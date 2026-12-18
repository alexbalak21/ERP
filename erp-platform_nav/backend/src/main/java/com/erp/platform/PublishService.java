package com.erp.platform;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static com.erp.platform.Names.physical;

/** Turns metadata into physical PostgreSQL structures. */
@Service
public class PublishService {

    private final JdbcTemplate jdbc;

    public PublishService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    static String sqlType(String type, Integer len) {
        return switch (type) {
            case "STRING" -> "VARCHAR(" + (len == null ? 50 : len) + ")";
            case "TEXT" -> "TEXT";
            case "INTEGER" -> "BIGINT";
            case "DECIMAL" -> "NUMERIC(18,4)";
            case "BOOLEAN" -> "BOOLEAN";
            case "DATE" -> "DATE";
            case "DATETIME" -> "TIMESTAMP";
            default -> throw new IllegalArgumentException("Unsupported type " + type);
        };
    }

    @Transactional
    public Map<String, Object> publishTable(UUID tableId) {
        List<Map<String, Object>> t = jdbc.queryForList("SELECT code FROM meta_tables WHERE id=?", tableId);
        if (t.isEmpty()) throw new IllegalArgumentException("Unknown table");
        String code = (String) t.get(0).get("code");
        String phys = code.toLowerCase();
        List<Map<String, Object>> fields = jdbc.queryForList(
                "SELECT code, field_type, field_length FROM meta_fields WHERE table_id=? ORDER BY seq", tableId);

        Set<String> existing = new HashSet<>(jdbc.queryForList(
                "SELECT column_name FROM information_schema.columns WHERE table_schema = current_schema() AND table_name = ?",
                String.class, phys));

        List<String> log = new ArrayList<>();
        try {
            if (existing.isEmpty()) {
                StringBuilder sb = new StringBuilder("CREATE TABLE " + physical(code) + " (\n  id UUID PRIMARY KEY DEFAULT gen_random_uuid()");
                for (var f : fields) {
                    sb.append(",\n  ").append(physical((String) f.get("code"))).append(' ')
                            .append(sqlType((String) f.get("field_type"), (Integer) f.get("field_length")));
                }
                sb.append(",\n  created_at TIMESTAMP NOT NULL DEFAULT now(),\n  updated_at TIMESTAMP NOT NULL DEFAULT now(),")
                        .append("\n  created_by VARCHAR(100),\n  updated_by VARCHAR(100)\n)");
                jdbc.execute(sb.toString());
                log.add(sb.toString());
            } else {
                for (var f : fields) {
                    String col = ((String) f.get("code")).toLowerCase();
                    if (!existing.contains(col)) {
                        String ddl = "ALTER TABLE " + physical(code) + " ADD COLUMN " + physical(col) + " "
                                + sqlType((String) f.get("field_type"), (Integer) f.get("field_length"));
                        jdbc.execute(ddl);
                        log.add(ddl);
                    }
                }
                if (log.isEmpty()) log.add("Nothing to change");
            }
            syncIndexes(tableId, code, log);
            syncRelations(tableId, code, log);
            jdbc.update("UPDATE meta_tables SET publication_status='PUBLISHED', updated_at=now() WHERE id=?", tableId);
            record(tableId, "PUBLISHED", String.join(";\n", log));
        } catch (RuntimeException e) {
            throw e; // transaction rolls back; the error is reported to the caller
        }
        return Map.of("table", code, "status", "PUBLISHED", "log", String.join(";\n", log));
    }

    private void syncIndexes(UUID tableId, String code, List<String> log) {
        var idx = jdbc.queryForList("SELECT id, name, unique_flag FROM meta_indexes WHERE table_id=?", tableId);
        for (var i : idx) {
            List<String> cols = jdbc.queryForList(
                    "SELECT f.code FROM meta_index_fields x JOIN meta_fields f ON f.id = x.field_id WHERE x.index_id=? ORDER BY x.sequence_order",
                    String.class, i.get("id"));
            String name = physical((String) i.get("name"));
            String ddl = "CREATE " + (Boolean.TRUE.equals(i.get("unique_flag")) ? "UNIQUE " : "") + "INDEX IF NOT EXISTS " + name
                    + " ON " + physical(code) + " (" + String.join(", ", cols.stream().map(Names::physical).toList()) + ")";
            jdbc.execute(ddl);
            log.add(ddl);
        }
    }

    /** MANY_TO_ONE: index on the source column; FK only when target table exists and target column is unique. */
    private void syncRelations(UUID tableId, String code, List<String> log) {
        var rels = jdbc.queryForList("""
                SELECT r.id, sf.code AS sc, tt.code AS tc, tf.id AS tfid, tf.code AS tfc, tt.publication_status AS tstatus
                FROM meta_relations r
                JOIN meta_fields sf ON sf.id = r.source_field_id
                JOIN meta_tables tt ON tt.id = r.target_table_id
                JOIN meta_fields tf ON tf.id = r.target_field_id
                WHERE r.source_table_id = ?""", tableId);
        for (var r : rels) {
            String sc = (String) r.get("sc"), tc = (String) r.get("tc"), tfc = (String) r.get("tfc");
            String idx = "ix_" + code.toLowerCase() + "_" + sc.toLowerCase();
            jdbc.execute("CREATE INDEX IF NOT EXISTS \"" + idx + "\" ON " + physical(code) + " (" + physical(sc) + ")");
            Integer uniq = jdbc.queryForObject("""
                    SELECT count(*) FROM meta_indexes i
                    WHERE i.unique_flag AND (SELECT count(*) FROM meta_index_fields x WHERE x.index_id = i.id) = 1
                      AND EXISTS (SELECT 1 FROM meta_index_fields x WHERE x.index_id = i.id AND x.field_id = ?)""",
                    Integer.class, r.get("tfid"));
            boolean targetReady = "PUBLISHED".equals(r.get("tstatus"));
            if (uniq == null || uniq == 0 || !targetReady) {
                log.add("Relation " + code + "." + sc + " -> " + tc + "." + tfc + ": index only (FK needs a published target table and a unique index on the target field)");
                continue;
            }
            String fk = "fk_" + code.toLowerCase() + "_" + sc.toLowerCase();
            Integer has = jdbc.queryForObject(
                    "SELECT count(*) FROM information_schema.table_constraints WHERE constraint_name = ? AND table_schema = current_schema()",
                    Integer.class, fk);
            if (has != null && has > 0) continue;
            String ddl = "ALTER TABLE " + physical(code) + " ADD CONSTRAINT \"" + fk + "\" FOREIGN KEY (" + physical(sc)
                    + ") REFERENCES " + physical(tc) + " (" + physical(tfc) + ")";
            jdbc.execute(ddl);
            log.add(ddl);
        }
    }

    @Transactional
    public Map<String, Object> publishObject(UUID objectId) {
        List<UUID> t = jdbc.queryForList("SELECT table_id FROM meta_objects WHERE id=?", UUID.class, objectId);
        if (t.isEmpty()) throw new IllegalArgumentException("Unknown object");
        Map<String, Object> result = publishTable(t.get(0));
        ensureFunction(objectId);
        return result;
    }

    /** Publishing an object makes it reachable from the menu: module (from menu group) + function. */
    private void ensureFunction(UUID objectId) {
        var o = jdbc.queryForList("SELECT code, label, menu_group FROM meta_objects WHERE id=?", objectId).get(0);
        String code = (String) o.get("code");
        Integer has = jdbc.queryForObject("SELECT count(*) FROM meta_functions WHERE object_id=? OR code=?", Integer.class, objectId, code);
        if (has != null && has > 0) return;
        String group = o.get("menu_group") == null ? "General" : (String) o.get("menu_group");
        String mcode = group.toUpperCase().replaceAll("[^A-Z0-9]+", "_");
        if (mcode.length() > 20) mcode = mcode.substring(0, 20);
        var m = jdbc.queryForList("SELECT id FROM meta_modules WHERE code=?", mcode);
        UUID moduleId;
        if (m.isEmpty()) {
            moduleId = UUID.randomUUID();
            jdbc.update("INSERT INTO meta_modules(id, code, label, display_order) VALUES (?,?,?,100)", moduleId, mcode, group);
        } else {
            moduleId = (UUID) m.get(0).get("id");
        }
        jdbc.update("INSERT INTO meta_functions(id, code, label, object_id, module_id) VALUES (?,?,?,?,?)",
                UUID.randomUUID(), code, o.get("label"), objectId, moduleId);
    }

    private void record(UUID tableId, String status, String log) {
        jdbc.update("INSERT INTO meta_publications(id, table_id, publication_status, publication_log) VALUES (?,?,?,?)",
                UUID.randomUUID(), tableId, status, log);
    }
}
