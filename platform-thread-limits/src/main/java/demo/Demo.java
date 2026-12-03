package demo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public final class Demo {

    public record Result(
            int poolSize,
            int requests,
            int blockingMs,
            long elapsedMs,
            long maxQueueWaitMs,
            int maxConcurrent,
            int completed) {
    }

    private Demo() {
    }

    public static Result run(int poolSize, int requests, int blockingMs) throws Exception {
        AtomicInteger threadNumber = new AtomicInteger();
        ThreadFactory factory = task -> new Thread(task, "platform-" + threadNumber.incrementAndGet());
        ExecutorService pool = Executors.newFixedThreadPool(poolSize, factory);

        CountDownLatch firstWave = new CountDownLatch(poolSize);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger active = new AtomicInteger();
        AtomicInteger maxActive = new AtomicInteger();
        AtomicInteger completed = new AtomicInteger();
        AtomicLong maxWait = new AtomicLong();
        List<Future<?>> futures = new ArrayList<>();

        long start = System.nanoTime();
        for (int i = 0; i < requests; i++) {
            int request = i;
            futures.add(pool.submit(() -> {
                long wait = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
                maxWait.accumulateAndGet(wait, Math::max);
                int now = active.incrementAndGet();
                maxActive.accumulateAndGet(now, Math::max);
                try {
                    if (request < poolSize) {
                        firstWave.countDown();
                        release.await();
                    }
                    Thread.sleep(blockingMs);
                    completed.incrementAndGet();
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("request interrupted", interrupted);
                } finally {
                    active.decrementAndGet();
                }
                return null;
            }));
        }

        if (!firstWave.await(5, TimeUnit.SECONDS)) {
            pool.shutdownNow();
            throw new IllegalStateException("first wave did not start");
        }
        release.countDown();

        for (Future<?> future : futures) {
            future.get();
        }
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);

        long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        return new Result(poolSize, requests, blockingMs, elapsed, maxWait.get(),
                maxActive.get(), completed.get());
    }

    public static void print(Result result) {
        System.out.println("NORMAL THREADS: fixed pool, blocking work");
        System.out.printf("  pool size       : %d platform threads%n", result.poolSize());
        System.out.printf("  requests        : %d%n", result.requests());
        System.out.printf("  blocking work   : %d ms per request%n", result.blockingMs());
        System.out.printf("  elapsed         : %.2f s%n", result.elapsedMs() / 1000.0);
        System.out.printf("  max concurrency : %d%n", result.maxConcurrent());
        System.out.printf("  max queue wait  : %d ms%n", result.maxQueueWaitMs());
        System.out.printf("  completed       : %d%n", result.completed());
    }
}
