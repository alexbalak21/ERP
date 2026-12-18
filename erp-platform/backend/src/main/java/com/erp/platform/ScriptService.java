package com.erp.platform;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.PolyglotException;
import org.graalvm.polyglot.ResourceLimits;
import org.graalvm.polyglot.Value;
import org.graalvm.polyglot.proxy.ProxyExecutable;
import org.graalvm.polyglot.proxy.ProxyObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Executes the JavaScript scripts bound to an object event.
 * Scripts see: record (mutable), operation, event, object.code, user.username, console.log.
 * No host access (files, network, threads, JVM classes) is granted; statements are capped.
 */
@Service
public class ScriptService {

    public static final List<String> EVENTS = List.of(
            "BEFORE_CREATE", "AFTER_CREATE", "BEFORE_UPDATE", "AFTER_UPDATE", "BEFORE_DELETE", "AFTER_DELETE");

    private static final Logger log = LoggerFactory.getLogger(ScriptService.class);
    private final JdbcTemplate jdbc;

    public ScriptService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * @param failOnError true for BEFORE_* events: a thrown error rejects the operation.
     *                    AFTER_* events only record the error in the history.
     */
    public void run(String objectCode, String event, String operation, Map<String, Object> record, boolean failOnError) {
        var scripts = jdbc.queryForList("""
                SELECT s.code, s.source_code FROM meta_object_scripts b
                JOIN meta_objects o ON o.id = b.object_id
                JOIN meta_scripts s ON s.id = b.script_id
                WHERE o.code = ? AND b.event = ? AND b.active AND s.active
                ORDER BY b.execution_order, s.code""", objectCode, event);

        for (var s : scripts) {
            String code = (String) s.get("code");
            long t0 = System.nanoTime();
            String status = "SUCCESS", error = null;
            try {
                exec((String) s.get("source_code"), objectCode, event, operation, record);
            } catch (PolyglotException e) {
                status = "ERROR";
                error = e.isCancelled() ? "Script cancelled (limit exceeded)" : e.getMessage();
            } catch (RuntimeException e) {
                status = "ERROR";
                error = e.getMessage();
            }
            long ms = (System.nanoTime() - t0) / 1_000_000;
            jdbc.update("INSERT INTO meta_script_history(id, script_code, object_code, event, duration_ms, status, error_message) VALUES (?,?,?,?,?,?,?)",
                    UUID.randomUUID(), code, objectCode, event, ms, status, error);
            if (error != null && failOnError) throw new IllegalArgumentException(error);
        }
    }

    private void exec(String source, String objectCode, String event, String operation, Map<String, Object> record) {
        ResourceLimits limits = ResourceLimits.newBuilder().statementLimit(200_000, null).build();
        try (Context ctx = Context.newBuilder("js").resourceLimits(limits).build()) {
            Value b = ctx.getBindings("js");
            b.putMember("record", ProxyObject.fromMap(record));
            b.putMember("operation", operation);
            b.putMember("event", event);
            b.putMember("object", ProxyObject.fromMap(new HashMap<>(Map.of("code", objectCode))));
            b.putMember("user", ProxyObject.fromMap(new HashMap<>(Map.of("username", "system"))));
            Map<String, Object> console = new HashMap<>();
            console.put("log", (ProxyExecutable) args -> {
                StringBuilder sb = new StringBuilder();
                for (Value a : args) sb.append(a).append(' ');
                log.info("[script {}] {}", objectCode, sb);
                return null;
            });
            b.putMember("console", ProxyObject.fromMap(console));
            ctx.eval("js", source);
        }
        // values assigned from JS may come back wrapped
        record.replaceAll((k, v) -> v instanceof Value val ? val.as(Object.class) : v);
    }
}
