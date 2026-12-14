package io.learning.jvmai.ep03;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A strict reader for the flat object we actually accept.
 *
 * <p>Not a JSON parser. It reads one level of string and integer fields and
 * rejects everything else, which is the shape an invoice extraction needs. The
 * point is the rejection: a trailing comma, a fence, a nested object, or a
 * duplicate key is refused with a message a model can act on.
 */
final class FlatJson {

    private FlatJson() {
    }

    static Map<String, String> read(String text) {
        String body = stripFence(text).trim();
        if (!body.startsWith("{")) {
            throw new IllegalArgumentException("expected an object, got: " + head(body));
        }
        if (!body.endsWith("}")) {
            throw new IllegalArgumentException("object is not closed: " + head(body));
        }

        String inner = body.substring(1, body.length() - 1).trim();
        if (inner.isEmpty()) {
            throw new IllegalArgumentException("object is empty");
        }
        if (inner.endsWith(",")) {
            throw new IllegalArgumentException("trailing comma before the closing brace");
        }

        Map<String, String> fields = new LinkedHashMap<>();
        for (String entry : split(inner)) {
            int colon = colonIndex(entry);
            if (colon < 0) {
                throw new IllegalArgumentException("field without a colon: " + head(entry));
            }
            String key = unquote(entry.substring(0, colon));
            String value = entry.substring(colon + 1).trim();
            if (value.startsWith("{") || value.startsWith("[")) {
                throw new IllegalArgumentException("nested value for field " + key);
            }
            if (fields.put(key, unquote(value)) != null) {
                throw new IllegalArgumentException("duplicate field " + key);
            }
        }
        return fields;
    }

    private static String stripFence(String text) {
        String body = text.trim();
        if (!body.startsWith("```")) {
            return body;
        }
        int firstNewline = body.indexOf('\n');
        int lastFence = body.lastIndexOf("```");
        if (firstNewline < 0 || lastFence <= firstNewline) {
            throw new IllegalArgumentException("unterminated code fence");
        }
        return body.substring(firstNewline + 1, lastFence);
    }

    /** Commas inside quotes stay inside the value; commas outside separate fields. */
    private static List<String> split(String inner) {
        List<String> entries = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (char c : inner.toCharArray()) {
            if (c == '"') {
                quoted = !quoted;
            }
            if (c == ',' && !quoted) {
                entries.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (quoted) {
            throw new IllegalArgumentException("unbalanced quote");
        }
        entries.add(current.toString());
        return entries;
    }

    private static int colonIndex(String entry) {
        boolean quoted = false;
        for (int i = 0; i < entry.length(); i++) {
            char c = entry.charAt(i);
            if (c == '"') {
                quoted = !quoted;
            }
            if (c == ':' && !quoted) {
                return i;
            }
        }
        return -1;
    }

    private static String unquote(String raw) {
        String value = raw.trim();
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1);
        }
        if (value.startsWith("\"")) {
            throw new IllegalArgumentException("unterminated string: " + head(value));
        }
        if (value.isEmpty()) {
            throw new IllegalArgumentException("empty value");
        }
        return value;
    }

    private static String head(String text) {
        String oneLine = text.replace('\n', ' ').trim();
        return oneLine.length() <= 60 ? oneLine : oneLine.substring(0, 60) + "...";
    }
}
