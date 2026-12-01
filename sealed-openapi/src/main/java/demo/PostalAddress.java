package demo;

public record PostalAddress(
        String line1,
        String city,
        @ApiPattern(Patterns.COUNTRY) String country) implements Contact {

    public PostalAddress {
        if (country == null || !Patterns.COUNTRY_RE.matcher(country).matches()) {
            throw new IllegalArgumentException("invalid country: " + country);
        }
    }
}
