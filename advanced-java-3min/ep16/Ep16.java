import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicInteger;

public class Ep16 {
    public static void main(String[] args) throws Exception {
        // Broken: plain read-then-write. Both threads read 0, both write 1.
        int[] plain = {0};
        CyclicBarrier bothRead = new CyclicBarrier(2);
        CountDownLatch done = new CountDownLatch(2);
        Runnable plainUpdate = () -> {
            try {
                int seen = plain[0];
                bothRead.await();
                plain[0] = seen + 1;
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                done.countDown();
            }
        };
        new Thread(plainUpdate).start();
        new Thread(plainUpdate).start();
        done.await();
        System.out.println("plain read-then-write: " + plain[0]
                + " of 2 updates (one lost)");

        // Fixed: CAS loop. Both threads expect 0; one wins, the other retries.
        AtomicInteger value = new AtomicInteger(0);
        AtomicInteger attempts = new AtomicInteger();
        CyclicBarrier start = new CyclicBarrier(2);
        Thread[] threads = new Thread[2];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                int seen;
                try {
                    seen = value.get();
                    start.await();
                } catch (Exception e) {
                    return;
                }
                while (true) {
                    attempts.incrementAndGet();
                    if (value.compareAndSet(seen, seen + 1)) {
                        break;
                    }
                    seen = value.get(); // someone else won: retry with fresh value
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        System.out.println("CAS loop: " + value.get() + " of 2 updates in "
                + attempts.get() + " compareAndSet attempts");
    }
}
