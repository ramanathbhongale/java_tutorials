package demo.after;

public final class Router {

    private Router() {
    }

    public static String route(Contact contact) {
        return switch (contact) {
            case Email email -> "inbox:" + email.address();
            case Phone phone -> "call:" + phone.number();
            case PostalAddress address -> "letter:" + address.city();
        };
    }
}
