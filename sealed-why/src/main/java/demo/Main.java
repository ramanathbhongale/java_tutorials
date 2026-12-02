package demo;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("BEFORE: plain interface, open set");
        System.out.println("  Email         -> " + demo.before.Router.route(
                new demo.before.Email("raman@example.com")));
        System.out.println("  Phone         -> " + demo.before.Router.route(
                new demo.before.Phone("+91 98765 43210")));
        System.out.println("  PostalAddress -> " + demo.before.Router.route(
                new demo.before.PostalAddress("Pune", "FC Road", "411004")));

        try {
            String route = demo.before.Router.route(new demo.external.Fax("+91 20 1234 5678"));
            System.out.println("  Fax           -> " + route);
        } catch (RuntimeException failure) {
            System.out.println("  Fax           -> " + failure);
            System.out.println("  (the build passed; the failure waited for a real Fax)");
        }

        System.out.println();
        System.out.println("AFTER: sealed interface, closed set");
        System.out.println("  Email         -> " + demo.after.Router.route(
                new demo.after.Email("raman@example.com")));
        System.out.println("  Phone         -> " + demo.after.Router.route(
                new demo.after.Phone("+91 98765 43210")));
        System.out.println("  PostalAddress -> " + demo.after.Router.route(
                new demo.after.PostalAddress("Pune", "FC Road", "411004")));
        System.out.println("  a fourth type is rejected by the compiler");
    }
}
