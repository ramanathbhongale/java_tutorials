package demo.before;

public final class Router {

    private Router() {
    }

    public static String route(Contact contact) {
        if (contact instanceof Email email) {
            return "inbox:" + email.address();
        }
        if (contact instanceof Phone phone) {
            return "call:" + phone.number();
        }
        if (contact instanceof PostalAddress address) {
            return "letter:" + address.city();
        }
        throw new IllegalArgumentException(
                "Unknown contact type: " + contact.getClass().getSimpleName());
    }
}
