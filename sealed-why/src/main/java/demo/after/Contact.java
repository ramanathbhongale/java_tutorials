package demo.after;

public sealed interface Contact permits Email, Phone, PostalAddress {
}
