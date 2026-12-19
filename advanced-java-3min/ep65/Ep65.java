import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class Ep65 {
    // Stand-in for StructuredTaskScope, which is preview in JDK 25 (JEP 505).
    static int[] run(boolean scoped) throws Exception {
        AtomicBoolean cancel = new AtomicBoolean(false);
        AtomicInteger finished = new AtomicInteger();
        AtomicInteger stopped = new AtomicInteger();

        Thread fail = Thread.ofVirtual().start(() -> sleep(20));
        Thread a = worker(400, cancel, finished, stopped);
        Thread b = worker(400, cancel, finished, stopped);

        fail.join();
        if (scoped) cancel.set(true);      // parent failure cancels siblings
        a.join();
        b.join();
        return new int[] { finished.get(), stopped.get() };
    }

    static Thread worker(long ms, AtomicBoolean cancel,
                         AtomicInteger finished, AtomicInteger stopped) {
        return Thread.ofVirtual().start(() -> {
            long end = System.nanoTime() + ms * 1_000_000L;
            while (System.nanoTime() < end) {
                if (cancel.get()) {
                    stopped.incrementAndGet();
                    return;
                }
                sleep(5);
            }
            finished.incrementAndGet();
        });
    }

    static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws Exception {
        int[] loose = run(false);
        int[] scope = run(true);

        System.out.println("plain threads: siblings kept running after failure: "
                + loose[0] + " finished, " + loose[1] + " cancelled");
        System.out.println("scope:         siblings cancelled on failure:        "
                + scope[0] + " finished, " + scope[1] + " cancelled");
        System.out.println("preview in JDK 25: StructuredTaskScope (JEP 505)");
    }
}
