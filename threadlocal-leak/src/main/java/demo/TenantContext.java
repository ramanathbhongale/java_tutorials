package demo;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * A request context in a thread local. The pool reuses the thread, so a value
 * that is not cleared outlives the request that set it.
 */
public final class TenantContext {

    private static final ThreadLocal<String> TENANT = new ThreadLocal<>();
    private static final InheritableThreadLocal<String> INHERITED = new InheritableThreadLocal<>();

    public record Report(String leakySecond, String fixedSecond, String inherited) {
    }

    private TenantContext() {
    }

    public static Report run() throws Exception {
        return new Report(secondRequest(false), secondRequest(true), inheritedChild());
    }

    /**
     * Request one sets the tenant and fails. Request two runs on the same thread
     * and takes whatever request one left behind.
     */
    private static String secondRequest(boolean cleanUpInFinally) throws Exception {
        try (ExecutorService pool = Executors.newFixedThreadPool(1)) {
            var failed = pool.submit(() -> {
                TENANT.set("acme");
                try {
                    throw new IllegalStateException("acme request failed");
                } finally {
                    if (cleanUpInFinally) {
                        TENANT.remove();
                    }
                }
            });
            try {
                failed.get();
            } catch (ExecutionException expected) {
                // The request failed. The question is what it left on the thread.
            }

            return pool.submit(() -> TENANT.get() == null ? "none" : TENANT.get())
                    .get(5, TimeUnit.SECONDS);
        }
    }

    /** A child virtual thread copies inheritable thread locals at creation. */
    private static String inheritedChild() throws Exception {
        INHERITED.set("acme");
        String[] seen = new String[1];
        Thread child = Thread.ofVirtual().start(() -> seen[0] = INHERITED.get());
        child.join();
        INHERITED.remove();
        return seen[0] == null ? "none" : seen[0];
    }

    public static void print(Report report) {
        System.out.println("THREAD LOCAL CONTEXT");
        System.out.printf("  no cleanup   : second request saw %s%n", report.leakySecond());
        System.out.printf("  finally block: second request saw %s%n", report.fixedSecond());
        System.out.printf("  child thread : saw %s%n", report.inherited());
    }
}
