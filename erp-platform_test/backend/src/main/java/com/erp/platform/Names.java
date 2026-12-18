package com.erp.platform;

import java.util.*;
import java.util.regex.Pattern;

final class Names {
    private Names() {}

    static final Pattern CODE = Pattern.compile("^[A-Za-z][A-Za-z0-9_]{0,49}$");
    static final Set<String> TYPES = Set.of("STRING", "TEXT", "INTEGER", "DECIMAL", "BOOLEAN", "DATE", "DATETIME");
    static final Set<String> RESERVED_COLUMNS = Set.of("id", "created_at", "updated_at", "created_by", "updated_by");

    static String code(Object v, String what) {
        String s = v == null ? "" : v.toString().trim();
        if (!CODE.matcher(s).matches())
            throw new IllegalArgumentException(what + " code must start with a letter and contain only letters, digits or _ (max 50)");
        return s.toUpperCase();
    }

    static String str(Object v) {
        return v == null ? null : v.toString();
    }

    /** physical (quoted) identifier from a metadata code */
    static String physical(String code) {
        return "\"" + code.toLowerCase() + "\"";
    }

    static String camel(String snake) {
        StringBuilder sb = new StringBuilder();
        boolean up = false;
        for (char c : snake.toCharArray()) {
            if (c == '_') { up = true; continue; }
            sb.append(up ? Character.toUpperCase(c) : c);
            up = false;
        }
        return sb.toString();
    }

    static Map<String, Object> camelKeys(Map<String, Object> row) {
        Map<String, Object> out = new LinkedHashMap<>();
        row.forEach((k, v) -> out.put(camel(k), v));
        return out;
    }
}
