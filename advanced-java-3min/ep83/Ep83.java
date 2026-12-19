import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class Ep83 {
    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newSingleThreadExecutor();
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicBoolean queuedRan = new AtomicBoolean();
        pool.submit(() -> {
            started.countDown();
            try {
                release.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        started.await();
        pool.submit(() -> queuedRan.set(true));
        pool.shutdown();
        boolean rejected = false;
        try {
            pool.submit(() -> { });
        } catch (RejectedExecutionException e) {
            rejected = true;
        }
        boolean terminatedEarly = pool.isTerminated();
        release.countDown();
        boolean finished = pool.awaitTermination(2, TimeUnit.SECONDS);
        System.out.println("shutdown: new task rejected = " + rejected);
        System.out.println("shutdown: terminated before await = " + terminatedEarly);
        System.out.println("shutdown: queued task ran = " + queuedRan.get());
        System.out.println("shutdown: awaitTermination = " + finished);

        ExecutorService nowPool = Executors.newSingleThreadExecutor();
        CountDownLatch startedNow = new CountDownLatch(1);
        CountDownLatch interrupted = new CountDownLatch(1);
        AtomicBoolean nowQueuedRan = new AtomicBoolean();
        nowPool.submit(() -> {
            startedNow.countDown();
            try {
                new CountDownLatch(1).await();
            } catch (InterruptedException e) {
                interrupted.countDown();
                Thread.currentThread().interrupt();
            }
        });
        startedNow.await();
        nowPool.submit(() -> nowQueuedRan.set(true));
        List<Runnable> pending = nowPool.shutdownNow();
        boolean stopped = nowPool.awaitTermination(2, TimeUnit.SECONDS);
        System.out.println("shutdownNow: pending returned = " + pending.size());
        System.out.println("shutdownNow: running task interrupted = "
                + (interrupted.getCount() == 0));
        System.out.println("shutdownNow: queued task ran = " + nowQueuedRan.get());
        System.out.println("shutdownNow: awaitTermination = " + stopped);
    }
}
