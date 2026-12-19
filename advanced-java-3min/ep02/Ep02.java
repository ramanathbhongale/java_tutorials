import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class Ep02 {
    static volatile boolean ready = false;
    static volatile boolean seen = false;
    static volatile int counter = 0;
    static final AtomicInteger atomic = new AtomicInteger();

    static boolean visibility() throws Exception {
        ready = false;
        seen = false;
        Thread reader = new Thread(() -> {
            long end = System.currentTimeMillis() + 1000;
            while (!ready && System.currentTimeMillis() < end) { }
            seen = ready;
        });
        reader.start();
        Thread.sleep(50);
        ready = true;
        reader.join();
        return seen;
    }

    static int runVolatile() throws Exception {
        counter = 0;
        CountDownLatch start = new CountDownLatch(1);
        Thread[] workers = new Thread[4];
        for (int t = 0; t < workers.length; t++) {
            workers[t] = new Thread(() -> {
                try { start.await(); } catch (InterruptedException e) { return; }
                for (int i = 0; i < 100_000; i++) counter++;
            });
            workers[t].start();
        }
        start.countDown();
        for (Thread w : workers) w.join();
        return counter;
    }

    static int runAtomic() throws Exception {
        atomic.set(0);
        CountDownLatch start = new CountDownLatch(1);
        Thread[] workers = new Thread[4];
        for (int t = 0; t < workers.length; t++) {
            workers[t] = new Thread(() -> {
                try { start.await(); } catch (InterruptedException e) { return; }
                for (int i = 0; i < 100_000; i++) atomic.incrementAndGet();
            });
            workers[t].start();
        }
        start.countDown();
        for (Thread w : workers) w.join();
        return atomic.get();
    }

    public static void main(String[] args) throws Exception {
        System.out.println("volatile flag seen by reader: " + visibility());
        System.out.println("volatile count++:  " + runVolatile() + " of 400000");
        System.out.println("AtomicInteger:     " + runAtomic() + " of 400000");
    }
}
