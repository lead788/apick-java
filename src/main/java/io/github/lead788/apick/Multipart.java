package io.github.lead788.apick;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** 값 하나가 파트 하나가 되는 multipart 직렬화. / Multipart serialization, one part per value. */
final class Multipart {
    private static final Set<String> FORBIDDEN = new HashSet<>(Arrays.asList("__proto__", "prototype", "constructor"));

    private final String boundary = "----apick" + UUID.randomUUID().toString().replace("-", "");
    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final boolean typed;

    private Multipart(boolean typed) {
        this.typed = typed;
    }

    static Multipart of(Map<String, ?> params, String endpoint) {
        Multipart m = new Multipart("/rest/json_to_excel".equals(endpoint));
        if (params != null) {
            for (Map.Entry<String, ?> e : params.entrySet()) {
                m.visit(e.getValue(), new ArrayList<>(Arrays.asList(e.getKey())));
            }
        }
        return m;
    }

    /** 쿼리 문자열용 평탄화 결과(이름→값). / Flattened name/value pairs for GET query strings. */
    static Map<String, String> flatten(Map<String, ?> params) {
        Multipart m = new Multipart(false);
        Map<String, String> result = new LinkedHashMap<>();
        if (params != null) {
            for (Map.Entry<String, ?> e : params.entrySet()) {
                m.collect(e.getValue(), new ArrayList<>(Arrays.asList(e.getKey())), result);
            }
        }
        return result;
    }

    String contentType() {
        return "multipart/form-data; boundary=" + boundary;
    }

    byte[] body() {
        byte[] tail = ("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8);
        byte[] head = out.toByteArray();
        byte[] all = new byte[head.length + tail.length];
        System.arraycopy(head, 0, all, 0, head.length);
        System.arraycopy(tail, 0, all, head.length, tail.length);
        return all;
    }

    private static String fieldName(List<String> parts) {
        StringBuilder b = new StringBuilder(parts.get(0));
        for (int k = 1; k < parts.size(); k++) b.append('[').append(parts.get(k)).append(']');
        return b.toString();
    }

    private static void check(List<String> parts) {
        if (parts.size() > 12) throw new IllegalArgumentException("Invalid form field path.");
        for (String p : parts) {
            if (FORBIDDEN.contains(p) || p.indexOf('[') >= 0 || p.indexOf(']') >= 0) {
                throw new IllegalArgumentException("Invalid form field path.");
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Object> asList(Object v) {
        if (v instanceof List) return (List<Object>) v;
        if (v instanceof Object[]) return Arrays.asList((Object[]) v);
        return null;
    }

    @SuppressWarnings("unchecked")
    private static Map<Object, Object> asMap(Object v) {
        return v instanceof Map ? (Map<Object, Object>) v : null;
    }

    private void visit(Object value, List<String> parts) {
        check(parts);
        boolean cell = typed && "data_list".equals(parts.get(0));
        if (value == null && !cell) return;
        if (value instanceof ApickFile) {
            ApickFile f = (ApickFile) value;
            file(fieldName(parts), f.getFilename(), f.getContentType(), f.getBytes());
            return;
        }
        if (value instanceof byte[]) {
            file(fieldName(parts), "file", "application/octet-stream", (byte[]) value);
            return;
        }
        Map<Object, Object> map = asMap(value);
        List<Object> list = asList(value);
        boolean nonEmpty = (map != null && !map.isEmpty()) || (list != null && !list.isEmpty());
        if (nonEmpty) {
            if (cell) field(typeName(parts), list != null ? "array" : "object");
            if (map != null) {
                for (Map.Entry<Object, Object> e : map.entrySet()) {
                    List<String> next = new ArrayList<>(parts);
                    next.add(String.valueOf(e.getKey()));
                    visit(e.getValue(), next);
                }
            } else {
                for (int k = 0; k < list.size(); k++) {
                    List<String> next = new ArrayList<>(parts);
                    next.add(Integer.toString(k));
                    visit(list.get(k), next);
                }
            }
            return;
        }
        boolean container = map != null || list != null;
        if (cell && !(value instanceof String)) {
            String t = value == null ? "null" : container ? (list != null ? "array" : "object")
                    : value instanceof Boolean ? "boolean" : value instanceof Number ? "number" : "string";
            field(typeName(parts), t);
        }
        if (!cell && container) return;
        field(fieldName(parts), container ? "" : Values.text(value));
    }

    private static String typeName(List<String> parts) {
        StringBuilder b = new StringBuilder("__apick_type");
        for (String p : parts) b.append('[').append(p).append(']');
        return b.toString();
    }

    private void collect(Object value, List<String> parts, Map<String, String> sink) {
        check(parts);
        if (value == null) return;
        Map<Object, Object> map = asMap(value);
        List<Object> list = asList(value);
        if (map != null) {
            for (Map.Entry<Object, Object> e : map.entrySet()) {
                List<String> next = new ArrayList<>(parts);
                next.add(String.valueOf(e.getKey()));
                collect(e.getValue(), next, sink);
            }
            return;
        }
        if (list != null) {
            for (int k = 0; k < list.size(); k++) {
                List<String> next = new ArrayList<>(parts);
                next.add(Integer.toString(k));
                collect(list.get(k), next, sink);
            }
            return;
        }
        sink.put(fieldName(parts), Values.text(value));
    }

    private static String esc(String v) {
        return v.replace("\\", "\\\\").replace("\"", "%22").replace("\r", "").replace("\n", "");
    }

    private void write(String s) {
        byte[] b = s.getBytes(StandardCharsets.UTF_8);
        out.write(b, 0, b.length);
    }

    private void field(String name, String value) {
        write("--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + esc(name) + "\"\r\n\r\n");
        write(value);
        write("\r\n");
    }

    private void file(String name, String filename, String contentType, byte[] bytes) {
        write("--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + esc(name) + "\"; filename=\""
                + esc(filename) + "\"\r\nContent-Type: " + contentType + "\r\n\r\n");
        out.write(bytes, 0, bytes.length);
        write("\r\n");
    }
}
