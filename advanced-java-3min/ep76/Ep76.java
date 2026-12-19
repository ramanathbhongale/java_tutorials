import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

public class Ep76 {
    static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // how long a new common pool task waits before it starts
    static long probeWaitMs() throws Exception {
        long t0 = System.nanoTime();
        CompletableFuture<Long> started = new CompletableFuture<>();
        CompletableFuture.runAsync(() ->
                started.complete((System.nanoTime() - t0) / 1_000_000));
        return started.get(5, TimeUnit.SECONDS);
    }

    static void occupy(ForkJoinPool pool, int tasks) {
        for (int i = 0; i < tasks; i++) {
            pool.submit(() -> sleep(400));
        }
    }

    public static void main(String[] args) throws Exception {
        ForkJoinPool common = ForkJoinPool.commonPool();
        int workers = common.getParallelism();
        System.out.println("common pool parallelism: " + workers);

        occupy(common, workers);
        System.out.println("broken: " + workers + " blocking tasks in common pool,"
                + " next task waited " + probeWaitMs() + " ms");
        Thread.sleep(600);

        System.out.println("fixed:  common pool free, next task waited "
                + probeWaitMs() + " ms");

        ForkJoinPool own = new ForkJoinPool(4);
        occupy(own, workers);
        System.out.println("fixed:  blocking in own pool of " + own.getParallelism()
                + ", common task waited " + probeWaitMs() + " ms");
        own.shutdown();
        System.out.println("rule:   never block in a pool you do not own");
    }
}
