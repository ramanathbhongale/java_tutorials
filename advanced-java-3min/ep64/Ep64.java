import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Ep64 {
    static final ThreadLocal<String> USER = new ThreadLocal<>();

    public static void main(String[] args) throws Exception {
        // Leaky path: set, never remove. The pool thread keeps the value.
        ExecutorService leaky = Executors.newFixedThreadPool(1);
        String t1 = leaky.submit(() -> {
            USER.set("alice");
            return Thread.currentThread().getName();
        }).get();
        String t2 = leaky.submit(Thread::currentThread).get().getName();
        String stale = leaky.submit(USER::get).get();
        leaky.shutdown();

        // Clean path: the binding is cleared in a finally block.
        ExecutorService clean = Executors.newFixedThreadPool(1);
        clean.submit(() -> {
            try {
                USER.set("bob");
            } finally {
                USER.remove();
            }
        }).get();
        String empty = clean.submit(USER::get).get();
        clean.shutdown();

        System.out.println("no remove:   next task on " + t2
                + " sees " + stale + " (thread reused: " + t1.equals(t2) + ")");
        System.out.println("with remove: next task sees " + empty);
        System.out.println("leak survives the task because the pool thread does");
    }
}
