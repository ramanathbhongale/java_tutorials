import java.util.concurrent.CountDownLatch;

public class Ep06 {
    static long sleepHoldsMonitor() throws Exception {
        Object lock = new Object();
        CountDownLatch inside = new CountDownLatch(1);
        Thread sleeper = new Thread(() -> {
            synchronized (lock) {
                inside.countDown();
                try { Thread.sleep(500); } catch (InterruptedException e) { }
            }
        });
        sleeper.start();
        inside.await();
        long t0 = System.nanoTime();
        synchronized (lock) { }
        long waited = (System.nanoTime() - t0) / 1_000_000;
        sleeper.join();
        return waited;
    }

    static long waitReleasesMonitor() throws Exception {
        Object lock = new Object();
        CountDownLatch inside = new CountDownLatch(1);
        Thread waiter = new Thread(() -> {
            synchronized (lock) {
                inside.countDown();
                try { lock.wait(500); } catch (InterruptedException e) { }
            }
        });
        waiter.start();
        inside.await();
        long t0 = System.nanoTime();
        synchronized (lock) { }
        long waited = (System.nanoTime() - t0) / 1_000_000;
        waiter.join();
        return waited;
    }

    public static void main(String[] args) throws Exception {
        System.out.println("sleep, other thread waited: " + sleepHoldsMonitor() + " ms");
        System.out.println("wait,  other thread waited: " + waitReleasesMonitor() + " ms");
    }
}
