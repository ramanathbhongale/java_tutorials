package demo;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public final class OrderBus {

    public record Result(
            String mode,
            int orders,
            int listeners,
            long slowestPublishMs,
            long elapsedMs,
            int handled) {
    }

    private OrderBus() {
    }

    /** Act 1: publish runs every listener on the caller's thread. */
    public static Result inline(List<Listener> listeners, List<OrderPlaced> orders) throws InterruptedException {
        long start = System.nanoTime();
        long slowest = 0;
        int handled = 0;
        for (OrderPlaced order : orders) {
            long publishStart = System.nanoTime();
            for (Listener listener : listeners) {
                listener.onOrderPlaced(order);
                handled++;
            }
            slowest = Math.max(slowest, millisSince(publishStart));
        }
        return new Result("inline", orders.size(), listeners.size(), slowest, millisSince(start), handled);
    }

    /** Act 2: publish hands each order to its own virtual thread. */
    public static Result virtual(List<Listener> listeners, List<OrderPlaced> orders) throws Exception {
        CountDownLatch done = new CountDownLatch(orders.size());
        AtomicInteger handled = new AtomicInteger();
        AtomicLong slowest = new AtomicLong();
        long start = 0;

        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            pool.submit(() -> { }).get();
            start = System.nanoTime();
            for (OrderPlaced order : orders) {
                long publishStart = System.nanoTime();
                pool.submit(() -> {
                    try {
                        for (Listener listener : listeners) {
                            listener.onOrderPlaced(order);
                            handled.incrementAndGet();
                        }
                    } finally {
                        done.countDown();
                    }
                    return null;
                });
                slowest.accumulateAndGet(millisSince(publishStart), Math::max);
            }
            if (!done.await(30, TimeUnit.SECONDS)) {
                throw new IllegalStateException("orders did not finish");
            }
        }

        return new Result("virtual", orders.size(), listeners.size(), slowest.get(),
                millisSince(start), handled.get());
    }

    public static void print(Result result) {
        if (result.mode().equals("inline")) {
            System.out.println("INLINE: listeners run on the publishing thread");
        } else {
            System.out.println("VIRTUAL: one virtual thread per order");
        }
        System.out.printf("  orders          : %d%n", result.orders());
        System.out.printf("  listeners       : %d%n", result.listeners());
        System.out.printf("  slowest publish : %d ms%n", result.slowestPublishMs());
        System.out.printf("  total           : %.2f s%n", result.elapsedMs() / 1000.0);
        System.out.printf("  handled         : %d%n", result.handled());
    }

    private static long millisSince(long startNanos) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
    }
}
