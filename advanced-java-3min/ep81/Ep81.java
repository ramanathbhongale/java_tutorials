import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class Ep81 {
    public static void main(String[] args) throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch finish = new CountDownLatch(1);
        AtomicBoolean runningAfterInterrupt = new AtomicBoolean();
        Thread ignores = new Thread(() -> {
            started.countDown();
            while (finish.getCount() > 0) Thread.onSpinWait();
            runningAfterInterrupt.set(true);
        });
        ignores.start();
        started.await();
        ignores.interrupt();
        Thread.sleep(50);
        boolean alive = ignores.isAlive();
        finish.countDown();
        ignores.join();
        System.out.println("ignores flag: still alive after interrupt = " + alive);

        CountDownLatch inLoop = new CountDownLatch(1);
        CountDownLatch exited = new CountDownLatch(1);
        Thread checks = new Thread(() -> {
            inLoop.countDown();
            while (!Thread.currentThread().isInterrupted()) Thread.onSpinWait();
            exited.countDown();
        });
        checks.start();
        inLoop.await();
        checks.interrupt();
        boolean cleanExit = exited.await(2, TimeUnit.SECONDS);
        checks.join();
        System.out.println("checks flag: loop exited cleanly = " + cleanExit);

        CountDownLatch sleeping = new CountDownLatch(1);
        AtomicBoolean restored = new AtomicBoolean();
        Thread sleeper = new Thread(() -> {
            try {
                sleeping.countDown();
                Thread.sleep(60_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                restored.set(Thread.currentThread().isInterrupted());
            }
        });
        sleeper.start();
        sleeping.await();
        long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
        while (sleeper.getState() != Thread.State.TIMED_WAITING
                && System.nanoTime() < end) {
            Thread.onSpinWait();
        }
        sleeper.interrupt();
        sleeper.join();
        System.out.println("sleeping: InterruptedException caught, flag restored = "
                + restored.get());
    }
}
