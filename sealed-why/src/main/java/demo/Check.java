package demo;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public final class Check {

    private Check() {
    }

    public static void main(String[] args) {
        if (demo.before.Contact.class.isSealed()) {
            throw new AssertionError("before.Contact must stay open");
        }
        if (!demo.after.Contact.class.isSealed()) {
            throw new AssertionError("after.Contact must be sealed");
        }

        Class<?>[] permits = demo.after.Contact.class.getPermittedSubclasses();
        if (permits.length != 3) {
            throw new AssertionError("expected 3 permitted types, found " + permits.length);
        }

        Set<String> names = Arrays.stream(permits)
                .map(Class::getSimpleName)
                .collect(Collectors.toSet());
        if (!names.equals(Set.of("Email", "Phone", "PostalAddress"))) {
            throw new AssertionError("unexpected permits: " + names);
        }

        if (!demo.after.Router.route(new demo.after.Email("a@b.com")).startsWith("inbox:")) {
            throw new AssertionError("email route is wrong");
        }
        if (!demo.after.Router.route(new demo.after.Phone("1")).startsWith("call:")) {
            throw new AssertionError("phone route is wrong");
        }
        if (!demo.after.Router.route(new demo.after.PostalAddress("x", "y", "z")).startsWith("letter:")) {
            throw new AssertionError("postal route is wrong");
        }

        System.out.println("CHECK OK: before is open, after is sealed with 3 permits, every route is covered");
    }
}
