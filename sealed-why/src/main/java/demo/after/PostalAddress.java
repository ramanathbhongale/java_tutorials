package demo.after;

public record PostalAddress(String city, String street, String postalCode) implements Contact {
}
