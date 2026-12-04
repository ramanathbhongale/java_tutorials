package demo;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Subtask;
import java.util.concurrent.TimeUnit;

public final class QuoteService {

    public record Result(
            String mode,
            long elapsedMs,
            int total,
            String error,
            int leaked,
            int cancelled,
            int finished) {
    }

    private QuoteService() {
    }

    /**
     * Act 1: one virtual thread per task, but nobody owns the group. The first
     * failure is caught and the caller keeps a partial quote.
     */
    public static Result manual() throws Exception {
        Ledger ledger = new Ledger();
        long start = System.nanoTime();
        int total = 0;
        String error = "none";
        int leaked;
        int cancelled;
        int finished;
        long elapsedMs;

        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Integer>> futures = List.of(
                    pool.submit(() -> ledger.work("pricing", 300, 30, false)),
                    pool.submit(() -> ledger.work("inventory", 500, 40, false)),
                    pool.submit(() -> ledger.work("shipping", 120, 15, true)),
                    pool.submit(() -> ledger.work("audit", 1200, 20, false)));

            try {
                for (Future<Integer> future : futures) {
                    total += future.get();
                }
            } catch (ExecutionException failed) {
                error = failed.getCause().getMessage();
            }
            leaked = ledger.active();
            cancelled = ledger.cancelled();
            finished = ledger.finished();
            elapsedMs = elapsed(start);
        }

        return new Result("manual", elapsedMs, total, error, leaked, cancelled, finished);
    }

    /** Act 2: one scope owns the four tasks. One failure cancels the rest. */
    public static Result structured() throws Exception {
        Ledger ledger = new Ledger();
        long start = System.nanoTime();
        int total = 0;
        String error = "none";

        try (StructuredTaskScope.ShutdownOnFailure scope =
                     new StructuredTaskScope.ShutdownOnFailure()) {
            Subtask<Integer> pricing = scope.fork(() -> ledger.work("pricing", 300, 30, false));
            Subtask<Integer> inventory = scope.fork(() -> ledger.work("inventory", 500, 40, false));
            Subtask<Integer> shipping = scope.fork(() -> ledger.work("shipping", 120, 15, true));
            Subtask<Integer> audit = scope.fork(() -> ledger.work("audit", 1200, 20, false));

            scope.join();
            try {
                scope.throwIfFailed();
                total = pricing.get() + inventory.get() + shipping.get() + audit.get();
            } catch (ExecutionException failed) {
                error = failed.getCause().getMessage();
            }
        }

        return new Result("structured", elapsed(start), total, error, ledger.active(),
                ledger.cancelled(), ledger.finished());
    }

    public static void print(Result result) {
        if (result.mode().equals("manual")) {
            System.out.println("MANUAL: executor, no owner");
        } else {
            System.out.println("STRUCTURED: one scope owns every task");
        }
        System.out.printf("  elapsed   : %d ms%n", result.elapsedMs());
        System.out.printf("  total     : %d%n", result.total());
        System.out.printf("  error     : %s%n", result.error());
        System.out.printf("  leaked    : %d still running when the method returned%n", result.leaked());
        System.out.printf("  cancelled : %d%n", result.cancelled());
        System.out.printf("  finished  : %d%n", result.finished());
    }

    private static long elapsed(long startNanos) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
    }
}
