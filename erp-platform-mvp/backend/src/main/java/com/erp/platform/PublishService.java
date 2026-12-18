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
            jdbc.update("UPDATE meta_tables SET publication_status='PUBLISHED', updated_at=now() WHERE id=?", tableId);
            record(tableId, "PUBLISHED", String.join(";\n", log));
        } catch (RuntimeException e) {
            throw e; // transaction rolls back; the error is reported to the caller
        }
        return Map.of("table", code, "status", "PUBLISHED", "log", String.join(";\n", log));
    }

    @Transactional
    public Map<String, Object> publishObject(UUID objectId) {
        List<UUID> t = jdbc.queryForList("SELECT table_id FROM meta_objects WHERE id=?", UUID.class, objectId);
        if (t.isEmpty()) throw new IllegalArgumentException("Unknown object");
        return publishTable(t.get(0));
    }

    private void record(UUID tableId, String status, String log) {
        jdbc.update("INSERT INTO meta_publications(id, table_id, publication_status, publication_log) VALUES (?,?,?,?)",
                UUID.randomUUID(), tableId, status, log);
    }
}
