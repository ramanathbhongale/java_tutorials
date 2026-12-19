import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantLock;

public class Ep82 {
    static volatile long sink;

    static long work(long v) {
        for (int i = 0; i < 800; i++) {
            v = (v * 31 + i) ^ (v >>> 7);
        }
        return v;
    }

    static void run(boolean striped, int rounds, boolean print) throws Exception {
        ReentrantLock global = new ReentrantLock();
        ReentrantLock[] stripes = new ReentrantLock[16];
        for (int i = 0; i < stripes.length; i++) stripes[i] = new ReentrantLock();
        long[] counts = new long[16];
        CountDownLatch start = new CountDownLatch(1);
        Thread[] threads = new Thread[4];
        for (int t = 0; t < threads.length; t++) {
            threads[t] = new Thread(() -> {
                try { start.await(); } catch (InterruptedException e) { return; }
                for (int r = 0; r < rounds; r++) {
                    for (int k = 0; k < counts.length; k++) {
                        ReentrantLock lock = striped ? stripes[k] : global;
                        lock.lock();
                        try {
                            counts[k]++;
                            sink = work(counts[k]);
                        } finally {
                            lock.unlock();
                        }
                    }
                }
            });
            threads[t].start();
        }
        long t0 = System.nanoTime();
        start.countDown();
        for (Thread t : threads) t.join();
        long ms = (System.nanoTime() - t0) / 1_000_000;
        if (print) {
            long total = 0;
            for (long c : counts) total += c;
            System.out.println((striped ? "16 stripes : " : "single lock: ")
                    + ms + " ms, total=" + total);
        }
    }

    static boolean tryFromOtherThread(ReentrantLock lock) throws Exception {
        AtomicBoolean got = new AtomicBoolean();
        Thread t = new Thread(() -> {
            boolean ok = lock.tryLock();
            if (ok) lock.unlock();
            got.set(ok);
        });
        t.start();
        t.join();
        return got.get();
    }

    public static void main(String[] args) throws Exception {
        ReentrantLock global = new ReentrantLock();
        global.lock();
        boolean globalFree = tryFromOtherThread(global);
        global.unlock();
        ReentrantLock[] stripes = new ReentrantLock[16];
        for (int i = 0; i < stripes.length; i++) stripes[i] = new ReentrantLock();
        stripes[0].lock();
        boolean otherStripeFree = tryFromOtherThread(stripes[1]);
        stripes[0].unlock();
        System.out.println("stripe 0 held, stripe 1 acquired = " + otherStripeFree);
        System.out.println("single lock held, same lock acquired = " + globalFree);
        run(false, 100, false);   // warmup
        run(true, 100, false);
        run(false, 1000, true);
        run(true, 1000, true);
    }
}
