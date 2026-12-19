import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class Ep03 {
    static final ReentrantLock lock = new ReentrantLock();

    static void holder() {
        Thread t = new Thread(() -> {
            lock.lock();
            try { Thread.sleep(400); } catch (InterruptedException e) { }
            finally { lock.unlock(); }
        });
        t.setDaemon(true);
        t.start();
    }

    public static void main(String[] args) throws Exception {
        holder();
        Thread.sleep(50);
        long t0 = System.nanoTime();
        boolean got = lock.tryLock();
        long tryMs = (System.nanoTime() - t0) / 1_000_000;
        System.out.println("tryLock():            " + got + " after " + tryMs + " ms");

        t0 = System.nanoTime();
        got = lock.tryLock(1, TimeUnit.SECONDS);
        long waitMs = (System.nanoTime() - t0) / 1_000_000;
        if (got) lock.unlock();
        System.out.println("tryLock(1, SECONDS):  " + got + " after " + waitMs + " ms");

        lock.lock();
        lock.lock();
        System.out.println("hold count, nested:   " + lock.getHoldCount());
        lock.unlock();
        lock.unlock();
    }
}
