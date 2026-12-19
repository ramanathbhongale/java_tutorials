import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.Future;
import java.util.concurrent.RecursiveTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class Ep12 {
    static boolean fixedPoolTimesOut() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(1);
        try {
            Future<Integer> outer = pool.submit(() -> {
                Future<Integer> a = pool.submit(() -> 1);
                Future<Integer> b = pool.submit(() -> 2);
                return a.get() + b.get();
            });
            outer.get(500, TimeUnit.MILLISECONDS);
            return false;
        } catch (TimeoutException e) {
            return true;
        } finally {
            pool.shutdownNow();
        }
    }

    static class Sum extends RecursiveTask<Long> {
        final int lo, hi;
        Sum(int lo, int hi) { this.lo = lo; this.hi = hi; }
        protected Long compute() {
            if (hi - lo <= 10_000) {
                long s = 0;
                for (int i = lo; i < hi; i++) s += i;
                return s;
            }
            int mid = (lo + hi) >>> 1;
            Sum left = new Sum(lo, mid);
            Sum right = new Sum(mid, hi);
            left.fork();
            return right.compute() + left.join();
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("fixed pool, nested submit timed out: " + fixedPoolTimesOut());
        ForkJoinPool pool = new ForkJoinPool(4);
        System.out.println("fork-join sum 0..99999: " + pool.invoke(new Sum(0, 100_000)));
        System.out.println("fork-join parallelism:  " + pool.getParallelism());
        pool.shutdown();
    }
}
