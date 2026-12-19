public class Ep67 {
    // Distinct monitors that escape, so the JIT cannot elide the lock.
    static final Object[] LOCKS = new Object[1024];
    static {
        for (int i = 0; i < LOCKS.length; i++) LOCKS[i] = new Object();
    }

    static long run(boolean monitor, int tasks, long sleepMs) throws Exception {
        Thread[] threads = new Thread[tasks];
        long start = System.nanoTime();
        for (int i = 0; i < tasks; i++) {
            final Object lock = LOCKS[i];
            threads[i] = Thread.ofVirtual().start(() -> {
                if (monitor) {
                    synchronized (lock) {        // block while holding monitor
                        sleep(sleepMs);
                    }
                } else {
                    sleep(sleepMs);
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
        int cores = Runtime.getRuntime().availableProcessors();
        int tasks = cores * 20;

        long plain = median(false, tasks, 2);
        long pinned = median(true, tasks, 2);

        System.out.println("cores " + cores + ", tasks " + tasks
                + ", 2 ms blocking each, private monitors");
        System.out.println("no monitor:       " + plain + " ms (median of 3)");
        System.out.println("inside synchronized: " + pinned
                + " ms, carriers held");
    }

    static long median(boolean monitor, int tasks, long sleepMs) throws Exception {
        long[] runs = new long[3];
        for (int i = 0; i < runs.length; i++) runs[i] = run(monitor, tasks, sleepMs);
        java.util.Arrays.sort(runs);
        return runs[1];
    }
}
