package demo.before;

public record PostalAddress(String city, String street, String postalCode) implements Contact {
}
