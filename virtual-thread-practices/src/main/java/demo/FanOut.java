package demo;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A downstream that accepts ten calls at a time. Virtual threads are cheap, so
 * nothing stops the caller from sending all of them at once unless a semaphore
 * does.
 */
public final class FanOut {

    private static final int CALLS = 500;
    private static final int DOWNSTREAM_SLOTS = 10;
    private static final long CALL_MS = 40;

    public record Result(int calls, int peak, long elapsedMs) {
    }

    private FanOut() {
    }

    public static Result unbounded() throws Exception {
        return run(null);
    }

    public static Result bounded() throws Exception {
        return run(new Semaphore(DOWNSTREAM_SLOTS));
    }

    private static Result run(Semaphore permits) throws Exception {
        CountDownLatch done = new CountDownLatch(CALLS);
        AtomicInteger inside = new AtomicInteger();
        AtomicInteger peak = new AtomicInteger();
        long begin = System.nanoTime();

        for (int i = 0; i < CALLS; i++) {
            Thread.ofVirtual().start(() -> {
                try {
                    if (permits != null) {
                        permits.acquire();
                    }
                    try {
                        int now = inside.incrementAndGet();
                        peak.accumulateAndGet(now, Math::max);
                        Thread.sleep(CALL_MS);
                    } finally {
                        inside.decrementAndGet();
                        if (permits != null) {
                            permits.release();
                        }
                    }
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        done.await(60, TimeUnit.SECONDS);
        return new Result(CALLS, peak.get(), TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - begin));
    }
}
