import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;

public class Ep21 {
    public static void main(String[] args) throws Exception {
        // CountDownLatch: once the count reaches zero, it stays open forever.
        CountDownLatch latch = new CountDownLatch(1);
        latch.countDown();
        boolean round1 = latch.await(1, TimeUnit.SECONDS);
        long t0 = System.nanoTime();
        boolean round2 = latch.await(200, TimeUnit.MILLISECONDS);
        long latchMs = (System.nanoTime() - t0) / 1_000_000;

        // CyclicBarrier: every await waits for both parties, round after round.
        CyclicBarrier barrier = new CyclicBarrier(2);
        long[] waits = new long[2];
        Thread worker = new Thread(() -> {
            try {
                for (int round = 0; round < 2; round++) {
                    Thread.sleep(40);
                    barrier.await();
                }
            } catch (Exception e) {
                Thread.currentThread().interrupt();
            }
        });
        worker.start();
        for (int round = 0; round < 2; round++) {
            long b0 = System.nanoTime();
            barrier.await();
            waits[round] = (System.nanoTime() - b0) / 1_000_000;
        }
        worker.join();

        System.out.println("CountDownLatch round 1: await returned " + round1);
        System.out.println("CountDownLatch round 2: await returned " + round2
                + " in " + latchMs + " ms, no worker present");
        System.out.println("CyclicBarrier round 1: main waited " + waits[0]
                + " ms, round 2: " + waits[1] + " ms (reused)");
    }
}
