import java.util.concurrent.*;

public class Ep50 {
    public static void main(String[] args) throws Exception {
        int threads = 8, perThread = 200_000;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        long[] checksum = new long[threads];
        for (int t = 0; t < threads; t++) {
            final int id = t;
            pool.submit(() -> {
                try { start.await(); } catch (InterruptedException e) { return; }
                long s = 0;
                for (int i = 0; i < perThread; i++) {
                    long[] cell = new long[2];
                    cell[0] = i;
                    s += cell[0];
                }
                checksum[id] = s;
                done.countDown();
            });
        }
        long t0 = System.nanoTime();
        start.countDown();
        done.await();
        long ms = (System.nanoTime() - t0) / 1_000_000;
        pool.shutdown();
        long total = 0;
        for (long c : checksum) total += c;
        System.out.println("threads: " + threads + ", allocations: " + (threads * perThread));
        System.out.println("elapsed: " + ms + " ms, checksum: " + total);
        System.out.println("each thread bumps its own TLAB, no global heap lock");
    }
}
