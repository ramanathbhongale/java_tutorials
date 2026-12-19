import java.util.concurrent.CyclicBarrier;

public class Ep04 {
    static void worker(Object first, Object second, CyclicBarrier gate) {
        Thread t = new Thread(() -> {
            try {
                synchronized (first) {
                    gate.await();
                    Thread.sleep(100);
                    synchronized (second) { }
                }
            } catch (Exception e) { }
        });
        t.setDaemon(true);
        t.start();
    }

    static int detectDeadlock() throws Exception {
        Object a = new Object();
        Object b = new Object();
        CyclicBarrier gate = new CyclicBarrier(2);
        worker(a, b, gate);
        worker(b, a, gate);
        Thread.sleep(500);
        long[] ids = java.lang.management.ManagementFactory.getThreadMXBean()
                .findDeadlockedThreads();
        return ids == null ? 0 : ids.length;
    }

    static boolean orderedRun() throws Exception {
        Object a = new Object();
        Object b = new Object();
        CyclicBarrier gate = new CyclicBarrier(2);
        worker(a, b, gate);
        Thread t = new Thread(() -> {
            try {
                gate.await();
                Thread.sleep(100);
                synchronized (a) {
                    synchronized (b) { }
                }
            } catch (Exception e) { }
        });
        t.start();
        t.join(2000);
        return !t.isAlive();
    }

    public static void main(String[] args) throws Exception {
        System.out.println("opposite order, deadlocked threads: " + detectDeadlock());
        System.out.println("consistent order, finished:         " + orderedRun());
    }
}
