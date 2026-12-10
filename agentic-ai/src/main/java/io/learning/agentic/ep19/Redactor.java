package io.learning.agentic.ep19;

import java.util.regex.Pattern;

/**
 * Redact before egress, not after. Every token that leaves is a data transfer,
 * and a redaction applied to the log is applied too late to help the customer.
 */
public final class Redactor {

    private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+\\.[\\w.]+");
    private static final Pattern CARD = Pattern.compile("\\b(?:\\d[ -]?){13,19}\\b");
    private static final Pattern PHONE = Pattern.compile("\\+?\\d{2,3}[ -]?\\d{8,10}\\b");

    private Redactor() {
    }

    public static String redact(String text) {
        if (text == null) {
            throw new IllegalArgumentException("text is required");
        }
        String out = EMAIL.matcher(text).replaceAll("[email]");
        out = CARD.matcher(out).replaceAll("[card]");
        return PHONE.matcher(out).replaceAll("[phone]");
    }

    public static boolean looksClean(String text) {
        return EMAIL.matcher(text).find() || CARD.matcher(text).find() || PHONE.matcher(text).find()
                ? false
                : true;
    }
}
