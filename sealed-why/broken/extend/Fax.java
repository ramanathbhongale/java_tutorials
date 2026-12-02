package external;

/**
 * Expected to fail: Fax is not in the permits clause of demo.after.Contact.
 */
public record Fax(String number) implements demo.after.Contact {
}
