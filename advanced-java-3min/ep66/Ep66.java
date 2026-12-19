import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class Ep66 {
    static int peakInFlight(ExecutorService pool, int tasks, long holdMs)
            throws Exception {
        AtomicInteger active = new AtomicInteger();
        AtomicInteger peak = new AtomicInteger();
        CountDownLatch done = new CountDownLatch(tasks);
        for (int i = 0; i < tasks; i++) {
            pool.execute(() -> {
                int now = active.incrementAndGet();
                peak.accumulateAndGet(now, Math::max);
                try {
                    Thread.sleep(holdMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                active.decrementAndGet();
                done.countDown();
            });
        }
        done.await();
        return peak.get();
    }

    public static void main(String[] args) throws Exception {
        int requests = 4;

        ExecutorService platform = Executors.newFixedThreadPool(2);
        int onPlatform = peakInFlight(platform, requests, 150);
        platform.shutdown();

        ExecutorService virtual = Executors.newVirtualThreadPerTaskExecutor();
        int onVirtual = peakInFlight(virtual, requests, 150);
        virtual.shutdown();

        System.out.println("4 blocking requests on 2 platform threads: peak "
                + onPlatform + " in flight");
        System.out.println("4 blocking requests on virtual threads:    peak "
                + onVirtual + " in flight");
        System.out.println("queued behind the pool: " + (requests - onPlatform));
    }
}
