import java.util.concurrent.locks.ReentrantLock;

public class Ep68 {
    static final Object[] MONITORS = new Object[1024];
    static final ReentrantLock[] LOCKS = new ReentrantLock[1024];
    static {
        for (int i = 0; i < 1024; i++) {
            MONITORS[i] = new Object();
            LOCKS[i] = new ReentrantLock();
        }
    }

    static long run(boolean monitor, int tasks, long sleepMs) throws Exception {
        Thread[] threads = new Thread[tasks];
        long start = System.nanoTime();
        for (int i = 0; i < tasks; i++) {
            final int id = i;
            threads[i] = Thread.ofVirtual().start(() -> {
                if (monitor) {
                    synchronized (MONITORS[id]) {
                        sleep(sleepMs);
                    }
                } else {
                    LOCKS[id].lock();
                    try {
                        sleep(sleepMs);
                    } finally {
                        LOCKS[id].unlock();
                    }
                }
            });
        }
        for (Thread t : threads) t.join();
        return (System.nanoTime() - start) / 1_000_000;
    }

    static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws Exception {
        int tasks = Runtime.getRuntime().availableProcessors() * 20;

        long monitor = median(true, tasks, 2);
        long lock = median(false, tasks, 2);

        System.out.println("runtime " + Runtime.version()
                + ", tasks " + tasks + ", 2 ms blocking each");
        System.out.println("synchronized:   " + monitor
                + " ms, carrier pinned (median of 3)");
        System.out.println("ReentrantLock:  " + lock + " ms, carrier released");
    }

    static long median(boolean monitor, int tasks, long sleepMs) throws Exception {
        long[] runs = new long[3];
        for (int i = 0; i < runs.length; i++) runs[i] = run(monitor, tasks, sleepMs);
        java.util.Arrays.sort(runs);
        return runs[1];
    }
}
