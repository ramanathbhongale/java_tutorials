import java.util.concurrent.locks.StampedLock;

public class Ep86 {
    static int x = 1;
    static int y = 1;
    static final StampedLock lock = new StampedLock();

    public static void main(String[] args) throws Exception {
        long stamp = lock.tryOptimisticRead();
        int oldX = x;
        int oldY = y;
        Thread writer = new Thread(() -> {
            long writeStamp = lock.writeLock();
            try {
                x = 2;
                y = 2;
            } finally {
                lock.unlockWrite(writeStamp);
            }
        });
        writer.start();
        writer.join();
        boolean stillValid = lock.validate(stamp);
        System.out.println("optimistic read: x=" + oldX + " y=" + oldY
                + ", validate=" + stillValid);

        long readStamp = lock.readLock();
        try {
            System.out.println("re-read under readLock: x=" + x + " y=" + y);
        } finally {
            lock.unlockRead(readStamp);
        }

        long writeStamp = lock.writeLock();
        long reentrantTry;
        try {
            reentrantTry = lock.tryWriteLock();
        } finally {
            lock.unlockWrite(writeStamp);
        }
        System.out.println("tryWriteLock while write lock held = " + reentrantTry);
    }
}
