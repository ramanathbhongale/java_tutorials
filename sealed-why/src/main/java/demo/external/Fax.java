package demo.external;

/**
 * Added by another team. The open interface accepts it with no warning.
 */
public record Fax(String number) implements demo.before.Contact {
}
