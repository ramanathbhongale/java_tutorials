import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

public class Ep22 {
    static final int THREADS = 8;

    static int run(Semaphore permits) throws Exception {
        AtomicInteger inSection = new AtomicInteger();
        AtomicInteger max = new AtomicInteger();
        CountDownLatch start = new CountDownLatch(1);
        Thread[] threads = new Thread[THREADS];
        for (int i = 0; i < THREADS; i++) {
            threads[i] = new Thread(() -> {
                try {
                    start.await();
                } catch (InterruptedException e) {
                    return;
                }
                boolean acquired = false;
                try {
                    if (permits != null) {
                        permits.acquire();
                        acquired = true;
                    }
                    max.accumulateAndGet(inSection.incrementAndGet(), Math::max);
                    Thread.sleep(200);
                    inSection.decrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    if (acquired) {
                        permits.release();
                    }
                }
            });
            threads[i].start();
        }
        start.countDown();
        for (Thread t : threads) t.join();
        return max.get();
    }

    public static void main(String[] args) throws Exception {
        int unbounded = run(null);
        Semaphore three = new Semaphore(3);
        int limited = run(three);

        // A Semaphore(1) is a mutex, but the same thread cannot re-acquire it.
        Semaphore one = new Semaphore(1);
        one.acquire();
        boolean secondAcquire = one.tryAcquire();
        one.release();

        System.out.println("no semaphore: max threads in section = " + unbounded
                + " of " + THREADS);
        System.out.println("Semaphore(3): max threads in section = " + limited
                + " of " + THREADS);
        System.out.println("Semaphore(1) second tryAcquire on same thread: "
                + secondAcquire + " (not reentrant)");
        System.out.println("Semaphore(3) permits left after run: "
                + three.availablePermits());
    }
}
