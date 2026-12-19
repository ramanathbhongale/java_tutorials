import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.locks.ReentrantLock;

public class Ep05 {
    static int retries;
    static int completed;
    static final int CAP = 2000;

    static void attempt(ReentrantLock first, ReentrantLock second,
                        boolean opposite, CountDownLatch start,
                        CyclicBarrier bothHold) throws Exception {
        start.await();
        for (int i = 0; i < CAP; i++) {
            first.lock();
            try {
                if (opposite && i == 0) bothHold.await();
                if (second.tryLock()) {
                    try { completed++; } finally { second.unlock(); }
                    return;
                }
                retries++;
            } finally {
                first.unlock();
            }
            if (opposite) Thread.yield();
        }
    }

    static void run(boolean ordered) throws Exception {
        retries = 0;
        completed = 0;
        ReentrantLock a = new ReentrantLock();
        ReentrantLock b = new ReentrantLock();
        CountDownLatch start = new CountDownLatch(1);
        CyclicBarrier bothHold = new CyclicBarrier(2);
        Thread t1 = new Thread(() -> { try { attempt(a, b, !ordered, start, bothHold); } catch (Exception e) { } });
        Thread t2 = new Thread(() -> { try { attempt(ordered ? a : b, ordered ? b : a, !ordered, start, bothHold); } catch (Exception e) { } });
        t1.start();
        t2.start();
        start.countDown();
        t1.join();
        t2.join();
    }

    public static void main(String[] args) throws Exception {
        run(false);
        System.out.println("polite opposite order: retries=" + retries + " completed=" + completed);
        run(true);
        System.out.println("consistent order:      retries=" + retries + " completed=" + completed);
    }
}
