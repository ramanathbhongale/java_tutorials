package demo;

import java.util.concurrent.atomic.AtomicInteger;

final class Ledger {

    private final AtomicInteger active = new AtomicInteger();
    private final AtomicInteger cancelled = new AtomicInteger();
    private final AtomicInteger finished = new AtomicInteger();

    int work(String name, long blockingMs, int amount, boolean fail) throws InterruptedException {
        active.incrementAndGet();
        try {
            Thread.sleep(blockingMs);
            if (fail) {
                throw new IllegalStateException(name + " offline");
            }
            return amount;
        } catch (InterruptedException interrupted) {
            cancelled.incrementAndGet();
            throw interrupted;
        } finally {
            active.decrementAndGet();
            finished.incrementAndGet();
        }
    }

    int active() {
        return active.get();
    }

    int cancelled() {
        return cancelled.get();
    }

    int finished() {
        return finished.get();
    }
}
