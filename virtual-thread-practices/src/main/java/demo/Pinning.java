package demo;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Eight virtual threads on one carrier, each sleeping while holding its own
 * lock. No contention: the only difference is a monitor, which pins the
 * carrier, and a ReentrantLock, which does not.
 */
public final class Pinning {

    private static final int THREADS = 8;
    private static final long HOLD_MS = 200;

    private Pinning() {
    }

    public static long monitor() throws Exception {
        return run(false);
    }

    public static long reentrant() throws Exception {
        return run(true);
    }

    private static long run(boolean reentrant) throws Exception {
        CountDownLatch ready = new CountDownLatch(THREADS);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(THREADS);
        ReentrantLock[] locks = new ReentrantLock[THREADS];
        Object[] monitors = new Object[THREADS];
        for (int i = 0; i < THREADS; i++) {
            locks[i] = new ReentrantLock();
            monitors[i] = new Object();
        }

        long begin = System.nanoTime();
        for (int i = 0; i < THREADS; i++) {
            int index = i;
            Thread.ofVirtual().start(() -> {
                ready.countDown();
                await(start);
                if (reentrant) {
                    locks[index].lock();
                    try {
                        sleep(HOLD_MS);
                    } finally {
                        locks[index].unlock();
                    }
                } else {
                    synchronized (monitors[index]) {
                        sleep(HOLD_MS);
                    }
                }
                done.countDown();
            });
        }

        ready.await();
        start.countDown();
        done.await(30, TimeUnit.SECONDS);
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - begin);
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
