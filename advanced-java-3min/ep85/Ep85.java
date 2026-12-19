import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class Ep85 {
    static boolean tryLockFromOtherThread(Lock lock, long waitMs) throws Exception {
        boolean[] got = new boolean[1];
        Thread t = new Thread(() -> {
            boolean ok = false;
            try {
                ok = lock.tryLock(waitMs, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            if (ok) lock.unlock();
            got[0] = ok;
        });
        t.start();
        t.join();
        return got[0];
    }

    public static void main(String[] args) throws Exception {
        ReentrantLock exclusive = new ReentrantLock();
        exclusive.lock();
        boolean secondExclusive = tryLockFromOtherThread(exclusive, 100);
        exclusive.unlock();

        ReentrantReadWriteLock rw = new ReentrantReadWriteLock();
        Lock read = rw.readLock();
        Lock write = rw.writeLock();
        read.lock();
        CountDownLatch secondReaderIn = new CountDownLatch(1);
        CountDownLatch secondReaderRelease = new CountDownLatch(1);
        Thread reader2 = new Thread(() -> {
            read.lock();
            try {
                secondReaderIn.countDown();
                try {
                    secondReaderRelease.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            } finally {
                read.unlock();
            }
        });
        reader2.start();
        boolean secondRead = secondReaderIn.await(2, TimeUnit.SECONDS);
        boolean writerDuringReaders = tryLockFromOtherThread(write, 100);
        secondReaderRelease.countDown();
        reader2.join();
        read.unlock();
        boolean writerAfter = tryLockFromOtherThread(write, 100);

        System.out.println("exclusive lock: second reader got in = " + secondExclusive);
        System.out.println("read lock: second reader got in while first held = "
                + secondRead);
        System.out.println("read lock: writer got in while readers held = "
                + writerDuringReaders);
        System.out.println("write lock: writer got in after readers left = "
                + writerAfter);
    }
}
