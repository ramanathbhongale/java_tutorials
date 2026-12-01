package demo;

public record Email(@ApiPattern(Patterns.EMAIL) String address) implements Contact {

    public Email {
        if (address == null || !Patterns.EMAIL_RE.matcher(address).matches()) {
            throw new IllegalArgumentException("invalid email: " + address);
        }
    }
}
