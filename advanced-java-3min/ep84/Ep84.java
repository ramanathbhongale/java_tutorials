import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Ep84 {
    public static void main(String[] args) throws Exception {
        ExecutorService plain = Executors.newSingleThreadExecutor();
        String plainName = plain.submit(() -> Thread.currentThread().getName()).get();
        boolean plainDaemon = plain.submit(() -> Thread.currentThread().isDaemon()).get();
        plain.shutdown();
        plain.awaitTermination(2, TimeUnit.SECONDS);
        System.out.println("default thread: " + plainName + ", daemon=" + plainDaemon);

        AtomicInteger counter = new AtomicInteger();
        CountDownLatch handlerCalled = new CountDownLatch(1);
        ThreadFactory factory = runnable -> {
            Thread t = new Thread(runnable, "worker-" + counter.incrementAndGet());
            t.setDaemon(true);
            t.setUncaughtExceptionHandler((thread, error) -> {
                System.out.println("uncaught on " + thread.getName() + ": " + error);
                handlerCalled.countDown();
            });
            return t;
        };
        ExecutorService custom = Executors.newSingleThreadExecutor(factory);
        String customName = custom.submit(() -> Thread.currentThread().getName()).get();
        boolean customDaemon = custom.submit(() -> Thread.currentThread().isDaemon()).get();
        custom.execute(() -> {
            throw new IllegalStateException("boom");
        });
        boolean handled = handlerCalled.await(2, TimeUnit.SECONDS);
        custom.shutdown();
        custom.awaitTermination(2, TimeUnit.SECONDS);
        System.out.println("custom thread: " + customName + ", daemon=" + customDaemon);
        System.out.println("uncaught handler called = " + handled);
    }
}
