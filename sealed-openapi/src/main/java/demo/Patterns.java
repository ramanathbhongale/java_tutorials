package demo;

import java.util.regex.Pattern;

final class Patterns {

    static final String EMAIL = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";
    static final String PHONE = "^\\+[1-9]\\d{7,14}$";
    static final String COUNTRY = "^[A-Z]{2}$";

    static final Pattern EMAIL_RE = Pattern.compile(EMAIL);
    static final Pattern PHONE_RE = Pattern.compile(PHONE);
    static final Pattern COUNTRY_RE = Pattern.compile(COUNTRY);

    private Patterns() {
    }
}
