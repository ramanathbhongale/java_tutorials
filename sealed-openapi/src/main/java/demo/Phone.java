package demo;

public record Phone(@ApiPattern(Patterns.PHONE) String number) implements Contact {

    public Phone {
        if (number == null || !Patterns.PHONE_RE.matcher(number).matches()) {
            throw new IllegalArgumentException("invalid phone: " + number);
        }
    }
}
