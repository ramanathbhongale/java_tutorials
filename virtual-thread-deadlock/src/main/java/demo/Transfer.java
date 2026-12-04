package demo;

import java.lang.management.ManagementFactory;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class Transfer {

    public record Result(
            String mode,
            long elapsedMs,
            int completed,
            int stuck,
            boolean detectorSawDeadlock) {
    }

    private Transfer() {
    }

    /** Act 1: each thread locks its own source first, so the pair can deadlock. */
    public static Result oppositeOrder(Account a, Account b, long holdMs) throws Exception {
        return run("opposite", a, b, holdMs, false);
    }

    /** Act 2: both threads take the lower account id first, so the orders agree. */
    public static Result orderedById(Account a, Account b, long holdMs) throws Exception {
        return run("ordered", a, b, holdMs, true);
    }

    private static Result run(String mode, Account a, Account b, long holdMs, boolean ordered)
            throws Exception {
        CountDownLatch ready = new CountDownLatch(2);
        AtomicInteger completed = new AtomicInteger();
        long start = System.nanoTime();

        Thread first = Thread.ofVirtual().start(
                () -> transfer(mode, a, b, holdMs, ordered, ready, completed));
        Thread second = Thread.ofVirtual().start(
                () -> transfer(mode, b, a, holdMs, ordered, ready, completed));

        long budgetMs = mode.equals("opposite") ? 2000 : 1500;
        first.join(budgetMs);
        long remaining = Math.max(1, budgetMs - TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
        second.join(remaining);

        int stuck = (first.isAlive() ? 1 : 0) + (second.isAlive() ? 1 : 0);
        boolean detector = ManagementFactory.getThreadMXBean().findDeadlockedThreads() != null;
        long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        return new Result(mode, elapsed, completed.get(), stuck, detector);
    }

    private static void transfer(String mode, Account from, Account to, long holdMs,
                                 boolean ordered, CountDownLatch ready, AtomicInteger completed) {
        ready.countDown();
        try {
            ready.await();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return;
        }

        Account first = ordered && to.id() < from.id() ? to : from;
        Account second = first == from ? to : from;

        first.lock().lock();
        try {
            sleep(holdMs);
            second.lock().lock();
            try {
                from.moveTo(to, 10);
            } finally {
                second.lock().unlock();
            }
        } finally {
            first.lock().unlock();
        }
        completed.incrementAndGet();
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    public static void print(Result result) {
        if (result.mode().equals("opposite")) {
            System.out.println("OPPOSITE LOCK ORDER");
        } else {
            System.out.println("ORDERED BY ACCOUNT ID");
        }
        System.out.printf("  elapsed       : %d ms%n", result.elapsedMs());
        System.out.printf("  completed     : %d of 2%n", result.completed());
        System.out.printf("  stuck threads : %d%n", result.stuck());
        System.out.printf("  ThreadMXBean  : %s%n",
                result.detectorSawDeadlock() ? "reported a deadlock" : "no deadlock found");
    }
}
