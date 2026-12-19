import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

public class Ep17 {
    static final int THREADS = 4;
    static final int PER_THREAD = 2_000_000;

    record Result(long total, long ms) {}

    static Result run(boolean useAdder) throws Exception {
        AtomicLong atomic = new AtomicLong();
        LongAdder adder = new LongAdder();
        CountDownLatch start = new CountDownLatch(1);
        Thread[] threads = new Thread[THREADS];
        for (int t = 0; t < THREADS; t++) {
            threads[t] = new Thread(() -> {
                try {
                    start.await();
                } catch (InterruptedException e) {
                    return;
                }
                for (int i = 0; i < PER_THREAD; i++) {
                    if (useAdder) {
                        adder.increment();
                    } else {
                        atomic.incrementAndGet();
                    }
                }
            });
            threads[t].start();
        }
        long t0 = System.nanoTime();
        start.countDown();
        for (Thread t : threads) t.join();
        long ms = (System.nanoTime() - t0) / 1_000_000;
        return new Result(useAdder ? adder.sum() : atomic.get(), ms);
    }

    public static void main(String[] args) throws Exception {
        run(false); // warm-up
        run(true);
        Result atomic = run(false);
        Result adder = run(true);
        long expected = (long) THREADS * PER_THREAD;
        System.out.println("AtomicLong: " + atomic.total() + " of " + expected
                + " in " + atomic.ms() + " ms");
        System.out.println("LongAdder:  " + adder.total() + " of " + expected
                + " in " + adder.ms() + " ms");
    }
}
