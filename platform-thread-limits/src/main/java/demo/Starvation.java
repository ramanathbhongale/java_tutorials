package demo;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public final class Starvation {

    private Starvation() {
    }

    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(1, task -> new Thread(task, "platform-1"));
        CountDownLatch started = new CountDownLatch(1);

        Future<?> slow = pool.submit(() -> {
            started.countDown();
            Thread.sleep(700);
            return null;
        });
        started.await();

        long enqueue = System.nanoTime();
        Future<Long> next = pool.submit(() ->
                TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - enqueue));
        long waited = next.get();

        slow.get();
        pool.shutdown();

        System.out.println("ONE PLATFORM THREAD: slow request blocks the next one");
        System.out.printf("  slow request held the thread for 700 ms%n");
        System.out.printf("  next request waited %d ms before it could start%n", waited);
    }
}
