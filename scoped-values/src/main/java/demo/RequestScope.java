package demo;

import java.util.concurrent.StructuredTaskScope;

/**
 * The same request context, bound to a scope instead of a thread. The value
 * exists only for the duration of run/call, and forked tasks see it.
 */
public final class RequestScope {

    public static final ScopedValue<String> TENANT = ScopedValue.newInstance();

    public record Report(
            String inside,
            String nested,
            String restored,
            String forked,
            boolean boundAfterRun,
            boolean boundedAfterRun) {
    }

    private RequestScope() {
    }

    public static Report run() throws Exception {
        String[] inside = new String[1];
        String[] nested = new String[1];
        String[] restored = new String[1];
        String[] forked = new String[1];

        ScopedValue.where(TENANT, "acme").run(() -> {
            inside[0] = TENANT.get();

            ScopedValue.where(TENANT, "globex").run(() -> nested[0] = TENANT.get());
            restored[0] = TENANT.get();

            try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
                var tenant = scope.fork(() -> TENANT.get());
                scope.join();
                forked[0] = tenant.get();
            } catch (Exception failed) {
                throw new IllegalStateException(failed);
            }
        });

        boolean boundAfter = TENANT.isBound();
        boolean boundedAfter;
        try {
            TENANT.get();
            boundedAfter = true;
        } catch (java.util.NoSuchElementException expected) {
            boundedAfter = false;
        }

        return new Report(inside[0], nested[0], restored[0], forked[0],
                boundAfter, boundedAfter);
    }

    public static void print(Report report) {
        System.out.println("SCOPED VALUE CONTEXT");
        System.out.printf("  request      : %s%n", report.inside());
        System.out.printf("  nested bind  : %s%n", report.nested());
        System.out.printf("  after nested : %s%n", report.restored());
        System.out.printf("  forked task  : %s%n", report.forked());
        System.out.printf("  after run    : bound=%s, readable=%s%n",
                report.boundAfterRun(), report.boundedAfterRun());
    }
}
