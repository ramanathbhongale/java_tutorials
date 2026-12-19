import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Ep09 {
    static long runIoBound(int threads) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < 64; i++) {
            tasks.add(() -> { Thread.sleep(100); return null; });
        }
        long t0 = System.nanoTime();
        List<Future<Void>> done = pool.invokeAll(tasks);
        long ms = (System.nanoTime() - t0) / 1_000_000;
        for (Future<Void> f : done) f.get();
        pool.shutdown();
        return ms;
    }

    public static void main(String[] args) throws Exception {
        int cores = Runtime.getRuntime().availableProcessors();
        System.out.println("availableProcessors: " + cores);
        System.out.println("IO-bound, 64 tasks of 100 ms wait:");
        System.out.println("  pool " + cores + ": " + runIoBound(cores) + " ms");
        System.out.println("  pool " + (cores * 4) + ": " + runIoBound(cores * 4) + " ms");
    }
}
