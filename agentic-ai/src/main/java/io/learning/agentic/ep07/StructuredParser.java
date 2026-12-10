package io.learning.agentic.ep07;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Strict binding of a reply to a type. No silent defaults, no partial objects:
 * a field that cannot be read is an error the model can see and correct.
 */
public final class StructuredParser {

    private static final Pattern CLAIM = Pattern.compile("\"claim\"\\s*:\\s*\"([^\"]*)\"");
    private static final Pattern SOURCE = Pattern.compile("\"source\"\\s*:\\s*\"([^\"]*)\"");
    private static final Pattern CONFIDENCE = Pattern.compile("\"confidence\"\\s*:\\s*(\\d+)");

    private StructuredParser() {
    }

    public static Answer parse(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("empty reply");
        }
        String claim = grab(CLAIM, json, "claim");
        String source = grab(SOURCE, json, "source");
        int confidence = Integer.parseInt(grab(CONFIDENCE, json, "confidence"));
        return new Answer(claim, source, confidence);
    }

    private static String grab(Pattern pattern, String json, String field) {
        Matcher m = pattern.matcher(json);
        if (!m.find()) {
            throw new IllegalArgumentException("missing field: " + field);
        }
        return m.group(1);
    }
}
