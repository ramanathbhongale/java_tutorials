package demo;

public sealed interface Contact permits Email, Phone, PostalAddress {
}
