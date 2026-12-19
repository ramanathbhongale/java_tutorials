import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class Ep80 {
    static Thread.State waitFor(Thread t, Thread.State want) throws InterruptedException {
        long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
        while (System.nanoTime() < end) {
            if (t.getState() == want) return want;
            Thread.onSpinWait();
        }
        return t.getState();
    }

    public static void main(String[] args) throws Exception {
        Thread fresh = new Thread(() -> { });
        System.out.println("platform NEW           : " + fresh.getState());

        CountDownLatch stop = new CountDownLatch(1);
        Thread runnable = new Thread(() -> {
            while (stop.getCount() > 0) Thread.onSpinWait();
        });
        runnable.start();
        System.out.println("platform RUNNABLE      : "
                + waitFor(runnable, Thread.State.RUNNABLE));
        stop.countDown();
        runnable.join();

        Object lock = new Object();
        CountDownLatch held = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        Thread holder = new Thread(() -> {
            synchronized (lock) {
                held.countDown();
                try { release.await(); } catch (InterruptedException e) { }
            }
        });
        holder.start();
        held.await();
        Thread blocked = new Thread(() -> { synchronized (lock) { } });
        blocked.start();
        System.out.println("platform BLOCKED       : "
                + waitFor(blocked, Thread.State.BLOCKED));
        release.countDown();
        blocked.join();
        holder.join();

        CountDownLatch never = new CountDownLatch(1);
        Thread waiting = new Thread(() -> {
            try { never.await(); } catch (InterruptedException e) { }
        });
        waiting.start();
        System.out.println("platform WAITING       : "
                + waitFor(waiting, Thread.State.WAITING));
        waiting.interrupt();
        waiting.join();

        Thread timed = new Thread(() -> {
            try { Thread.sleep(60_000); } catch (InterruptedException e) { }
        });
        timed.start();
        System.out.println("platform TIMED_WAITING : "
                + waitFor(timed, Thread.State.TIMED_WAITING));
        timed.interrupt();
        timed.join();

        Thread done = new Thread(() -> { });
        done.start();
        done.join();
        System.out.println("platform TERMINATED    : " + done.getState());

        Thread virtual = Thread.ofVirtual().start(() -> {
            try { Thread.sleep(60_000); } catch (InterruptedException e) { }
        });
        System.out.println("virtual TIMED_WAITING  : "
                + waitFor(virtual, Thread.State.TIMED_WAITING));
        virtual.interrupt();
        virtual.join();
    }
}
