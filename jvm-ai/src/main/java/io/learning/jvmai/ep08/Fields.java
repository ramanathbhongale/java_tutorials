package io.learning.jvmai.ep08;

/**
 * Reads one flat field out of one line of NDJSON.
 *
 * <p>Ollama streams one JSON object per line and every field this episode needs
 * is a string or a number at the top level. A real parser is a dependency; this
 * is thirty lines and it refuses to guess when the key is missing.
 */
public final class Fields {

    private Fields() {
    }

    /** The string value, or null when the key is absent. Escapes are unescaped. */
    public static String string(String line, String key) {
        int at = keyStart(line, key);
        if (at < 0 || at >= line.length() || line.charAt(at) != '"') {
            return null;
        }
        StringBuilder out = new StringBuilder();
        for (int i = at + 1; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\\' && i + 1 < line.length()) {
                char next = line.charAt(++i);
                out.append(switch (next) {
                    case 'n' -> '\n';
                    case 't' -> '\t';
                    case 'r' -> '\r';
                    default -> next;
                });
            } else if (c == '"') {
                return out.toString();
            } else {
                out.append(c);
            }
        }
        throw new IllegalArgumentException("string value for " + key + " is not closed");
    }

    /** The numeric value, or -1 when the key is absent. */
    public static long number(String line, String key) {
        int at = keyStart(line, key);
        if (at < 0) {
            return -1;
        }
        int end = at;
        while (end < line.length() && "-0123456789".indexOf(line.charAt(end)) >= 0) {
            end++;
        }
        return end == at ? -1 : Long.parseLong(line.substring(at, end));
    }

    private static int keyStart(String line, String key) {
        int at = line.indexOf("\"" + key + "\":");
        if (at < 0) {
            return -1;
        }
        int value = at + key.length() + 3;
        while (value < line.length() && line.charAt(value) == ' ') {
            value++;
        }
        return value;
    }
}
