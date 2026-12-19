import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Ep08 {
    static final ThreadLocal<byte[]> LOCAL = new ThreadLocal<>();

    static String withoutRemove(ExecutorService pool) throws Exception {
        pool.submit(() -> LOCAL.set(new byte[1_000_000])).get();
        return pool.submit(() -> "stale value present: " + (LOCAL.get() != null)).get();
    }

    static String withRemove(ExecutorService pool) throws Exception {
        pool.submit(() -> {
            try { LOCAL.set(new byte[1_000_000]); }
            finally { LOCAL.remove(); }
        }).get();
        return pool.submit(() -> "stale value present: " + (LOCAL.get() != null)).get();
    }

    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(1);
        System.out.println("no remove: " + withoutRemove(pool));
        System.out.println("remove:    " + withRemove(pool));
        pool.shutdown();
    }
}
