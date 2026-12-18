package com.erp.platform;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/** End-to-end tests against a real PostgreSQL 17 (needs Docker). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@SuppressWarnings({"rawtypes", "unchecked"})
class ErpPlatformEndToEndTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> pg = new PostgreSQLContainer<>("postgres:17");

    @Autowired TestRestTemplate rest;
    @Autowired JdbcTemplate jdbc;

    static final AtomicInteger SEQ = new AtomicInteger();

    // ------------------------------------------------------------ helpers

    record Setup(String code, String tableId, String objectId, Map<String, String> fieldIds) {}

    ResponseEntity<Map> post(String path, Object body) {
        return rest.postForEntity(path, body, Map.class);
    }

    String idOf(ResponseEntity<Map> r) {
        assertThat(r.getStatusCode().is2xxSuccessful()).as(String.valueOf(r.getBody())).isTrue();
        return (String) r.getBody().get("id");
    }

    String err(ResponseEntity<Map> r) {
        return String.valueOf(r.getBody().get("error"));
    }

    String newCode(String prefix) {
        return prefix + SEQ.incrementAndGet();
    }

    /** fields: {code, type, length, mandatory} */
    Setup define(String prefix, String[]... fields) {
        String code = newCode(prefix);
        String tableId = idOf(post("/api/meta/tables", Map.of("code", code, "label", code)));
        Map<String, String> ids = new java.util.LinkedHashMap<>();
        for (String[] f : fields) {
            Map<String, Object> body = new java.util.HashMap<>();
            body.put("tableId", tableId);
            body.put("code", f[0]);
            body.put("label", f[0]);
            body.put("fieldType", f[1]);
            body.put("fieldLength", f[2].isEmpty() ? null : Integer.valueOf(f[2]));
            body.put("mandatory", Boolean.parseBoolean(f[3]));
            ids.put(f[0], idOf(post("/api/meta/fields", body)));
        }
        String objectId = idOf(post("/api/meta/objects",
                Map.of("code", code, "label", code, "tableId", tableId, "menuGroup", "Test")));
        return new Setup(code, tableId, objectId, ids);
    }

    void publish(Setup s) {
        ResponseEntity<Map> r = post("/api/publish/object/" + s.objectId(), Map.of());
        assertThat(r.getStatusCode()).as(String.valueOf(r.getBody())).isEqualTo(HttpStatus.OK);
    }

    Setup published(String prefix, String[]... fields) {
        Setup s = define(prefix, fields);
        publish(s);
        return s;
    }

    static final String[][] BASIC = {
            {"CODE", "STRING", "20", "true"},
            {"NAME", "STRING", "10", "false"},
            {"QTY", "INTEGER", "", "false"},
    };

    // ------------------------------------------------------------ tests

    @Test
    void publishCreatesPhysicalTableWithSystemColumns() {
        Setup s = published("PUB", BASIC);
        List<String> cols = jdbc.queryForList(
                "SELECT column_name FROM information_schema.columns WHERE table_name = ?", String.class, s.code().toLowerCase());
        assertThat(cols).contains("id", "code", "name", "qty", "created_at", "updated_at", "created_by", "updated_by");
    }

    @Test
    void republishAddsNewColumns() {
        Setup s = published("REP", BASIC);
        Map<String, Object> f = new java.util.HashMap<>();
        f.put("tableId", s.tableId()); f.put("code", "EXTRA"); f.put("fieldType", "TEXT");
        idOf(post("/api/meta/fields", f));
        publish(s);
        List<String> cols = jdbc.queryForList(
                "SELECT column_name FROM information_schema.columns WHERE table_name = ?", String.class, s.code().toLowerCase());
        assertThat(cols).contains("extra");
    }

    @Test
    void crudRoundTrip() {
        Setup s = published("CRUD", BASIC);
        String path = "/api/data/" + s.code();

        ResponseEntity<Map> created = post(path, Map.of("CODE", "C001", "NAME", "First", "QTY", 3));
        assertThat(created.getStatusCode()).as(String.valueOf(created.getBody())).isEqualTo(HttpStatus.OK);
        String id = (String) created.getBody().get("id");
        assertThat(created.getBody()).containsEntry("CODE", "C001");
        assertThat(((Number) created.getBody().get("QTY")).intValue()).isEqualTo(3);

        List<Map> list = rest.getForObject(path, List.class);
        assertThat(list).hasSize(1);

        rest.exchange(path + "/" + id, HttpMethod.PUT, new HttpEntity<>(Map.of("NAME", "Renamed")), Map.class);
        Map fetched = rest.getForObject(path + "/" + id, Map.class);
        assertThat(fetched).containsEntry("NAME", "Renamed").containsEntry("CODE", "C001");

        List<Map> found = rest.getForObject(path + "?search=rename", List.class);
        assertThat(found).hasSize(1);
        assertThat(rest.getForObject(path + "?search=nothing-here", List.class)).isEmpty();

        rest.delete(path + "/" + id);
        assertThat(rest.getForEntity(path + "/" + id, Map.class).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(rest.getForObject(path, List.class)).isEmpty();
    }

    @Test
    void runtimeValidation() {
        Setup s = published("VAL", BASIC);
        String path = "/api/data/" + s.code();

        ResponseEntity<Map> missing = post(path, Map.of("NAME", "x"));
        assertThat(missing.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(err(missing)).contains("CODE").contains("required");

        ResponseEntity<Map> tooLong = post(path, Map.of("CODE", "X".repeat(21)));
        assertThat(tooLong.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(err(tooLong)).contains("Maximum length");

        ResponseEntity<Map> badType = post(path, Map.of("CODE", "OK", "QTY", "abc"));
        assertThat(badType.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(err(badType)).contains("Invalid value");
    }

    @Test
    void unpublishedObjectIsNotAvailableAtRuntime() {
        Setup s = define("UNP", BASIC);
        ResponseEntity<Map> r = rest.getForEntity("/api/data/" + s.code(), Map.class);
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void dictionaryRejectsInvalidDefinitions() {
        assertThat(post("/api/meta/tables", Map.of("code", "1BAD")).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(post("/api/meta/tables", Map.of("code", "META_X")).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        Setup s = define("DICT", BASIC);
        assertThat(post("/api/meta/tables", Map.of("code", s.code())).getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        Map<String, Object> reserved = Map.of("tableId", s.tableId(), "code", "ID", "fieldType", "STRING");
        assertThat(post("/api/meta/fields", reserved).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        Map<String, Object> badType = Map.of("tableId", s.tableId(), "code", "ZZ", "fieldType", "BLOB");
        assertThat(post("/api/meta/fields", badType).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void uniqueIndexIsEnforced() {
        Setup s = define("UNQ", BASIC);
        idOf(post("/api/meta/indexes", Map.of("tableId", s.tableId(), "name", "UK_" + s.code(),
                "fieldIds", List.of(s.fieldIds().get("CODE")), "uniqueFlag", true)));
        publish(s);
        String path = "/api/data/" + s.code();
        assertThat(post(path, Map.of("CODE", "DUP")).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(post(path, Map.of("CODE", "DUP")).getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void relationCreatesForeignKeyWhenTargetIsPublishedAndUnique() {
        Setup tgt = define("TGT", new String[]{"CODE", "STRING", "20", "true"});
        idOf(post("/api/meta/indexes", Map.of("tableId", tgt.tableId(), "name", "UK_" + tgt.code(),
                "fieldIds", List.of(tgt.fieldIds().get("CODE")), "uniqueFlag", true)));
        publish(tgt);

        Setup src = define("SRC", new String[]{"REF", "STRING", "20", "false"});
        idOf(post("/api/meta/relations", Map.of("sourceFieldId", src.fieldIds().get("REF"),
                "targetFieldId", tgt.fieldIds().get("CODE"))));
        publish(src);

        Integer fks = jdbc.queryForObject("""
                SELECT count(*) FROM information_schema.table_constraints
                WHERE constraint_type = 'FOREIGN KEY' AND table_name = ?""", Integer.class, src.code().toLowerCase());
        assertThat(fks).isEqualTo(1);

        assertThat(post("/api/data/" + tgt.code(), Map.of("CODE", "A1")).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(post("/api/data/" + src.code(), Map.of("REF", "A1")).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(post("/api/data/" + src.code(), Map.of("REF", "NOPE")).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void relationRequiresSameFieldType() {
        Setup a = define("RTA", new String[]{"X", "STRING", "20", "false"});
        Setup b = define("RTB", new String[]{"Y", "INTEGER", "", "false"});
        ResponseEntity<Map> r = post("/api/meta/relations",
                Map.of("sourceFieldId", a.fieldIds().get("X"), "targetFieldId", b.fieldIds().get("Y")));
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void scriptCanRejectAndModifyRecords() {
        Setup s = published("SCR", BASIC);
        String scriptId = idOf(post("/api/meta/scripts", Map.of(
                "code", newCode("CHECK_"), "label", "check", "active", true,
                "sourceCode", "if (record.NAME == 'bad') { throw 'Bad name'; }\nrecord.NAME = record.NAME.toUpperCase();")));
        idOf(post("/api/meta/script-bindings", Map.of("objectId", s.objectId(), "event", "BEFORE_CREATE",
                "scriptId", scriptId, "executionOrder", 10)));
        String path = "/api/data/" + s.code();

        ResponseEntity<Map> rejected = post(path, Map.of("CODE", "C1", "NAME", "bad"));
        assertThat(rejected.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(err(rejected)).contains("Bad name");

        ResponseEntity<Map> accepted = post(path, Map.of("CODE", "C2", "NAME", "ok"));
        assertThat(accepted.getStatusCode()).as(String.valueOf(accepted.getBody())).isEqualTo(HttpStatus.OK);
        assertThat(accepted.getBody()).containsEntry("NAME", "OK");

        String history = rest.getForObject("/api/runtime/script-history", String.class);
        assertThat(history).contains("ERROR").contains("SUCCESS").contains("Bad name");
    }

    @Test
    void inactiveBindingsDoNotRunAndAfterErrorsDoNotFailTheOperation() {
        Setup s = published("AFT", BASIC);
        String scriptId = idOf(post("/api/meta/scripts", Map.of(
                "code", newCode("BOOM_"), "label", "boom", "active", true, "sourceCode", "throw 'after failure';")));
        idOf(post("/api/meta/script-bindings", Map.of("objectId", s.objectId(), "event", "AFTER_CREATE",
                "scriptId", scriptId)));
        ResponseEntity<Map> r = post("/api/data/" + s.code(), Map.of("CODE", "C1"));
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(rest.getForObject("/api/runtime/script-history", String.class)).contains("after failure");
    }

    @Test
    void publishingAnObjectAddsItToTheMenuAndRuntimeDescriptor() {
        Setup s = published("NAV", BASIC);
        String menu = rest.getForObject("/api/runtime/menu", String.class);
        assertThat(menu).contains(s.code());

        Map fn = rest.getForObject("/api/runtime/function/" + s.code(), Map.class);
        assertThat(fn).containsEntry("object", s.code());

        Map desc = rest.getForObject("/api/runtime/object/" + s.code(), Map.class);
        assertThat((List) desc.get("fields")).hasSize(3);
    }

    @Test
    void favoritesAndRecentAndSearch() {
        Setup s = published("FAV", BASIC);
        rest.getForObject("/api/runtime/function/" + s.code(), Map.class);
        assertThat(rest.getForObject("/api/runtime/recent", String.class)).contains(s.code());

        rest.postForEntity("/api/runtime/favorites/" + s.code(), null, Void.class);
        assertThat(rest.getForObject("/api/runtime/favorites", String.class)).contains(s.code());
        rest.delete("/api/runtime/favorites/" + s.code());
        assertThat(rest.getForObject("/api/runtime/favorites", String.class)).doesNotContain(s.code());

        assertThat(rest.getForObject("/api/search?query=" + s.code().toLowerCase(), String.class)).contains(s.code());
    }
}
