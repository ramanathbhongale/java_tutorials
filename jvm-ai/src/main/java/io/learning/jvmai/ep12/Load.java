package io.learning.jvmai.ep12;

import io.learning.jvmai.ep08.OllamaChat;
import io.learning.jvmai.ep08.OllamaChat.Result;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Three ways to send the same 200 requests, measured against a real server.
 *
 * <p>Unbounded: one virtual thread per request, no gate. Capped: one permit per
 * server slot, so the wait becomes a queue you own. Capped and shed: a bounded
 * queue that refuses instead of timing out. The deadline is the same in all
 * three, so the difference is where the wait happens.
 */
public final class Load {

    public record Stats(String mode, int requests, int ok, int timeout, int shed,
                        double p50, double p95, double p99, long tokens, double wallSeconds) {

        public String row() {
            return String.format("%-9s | %3d ok | %3d timeout | %3d shed | %5.2f %5.2f %5.2f s | %5d tok | %5.1f s",
                    mode, ok, timeout, shed, p50, p95, p99, tokens, wallSeconds);
        }
    }

    private final OllamaChat chat;
    private final String model;
    private final String prompt;
    private final int maxTokens;
    private final Duration deadline;

    public Load(OllamaChat chat, String model, String prompt, int maxTokens, Duration deadline) {
        this.chat = chat;
        this.model = model;
        this.prompt = prompt;
        this.maxTokens = maxTokens;
        this.deadline = deadline;
    }

    /** One virtual thread per request, no gate: the shape of a naive fan-out. */
    public Stats unbounded(int requests) throws Exception {
        return run("unbounded", requests, new Semaphore(requests), -1);
    }

    /** One permit per server slot, unlimited waiting room: the deadline guards the call only. */
    public Stats capped(int requests, int permits) throws Exception {
        return run("capped" + permits, requests, new Semaphore(permits), -1);
    }

    /**
     * One permit per server slot, a bounded waiting room, and a budget that
     * starts when the request arrives: a request that cannot start inside the
     * deadline is refused now, not timed out later.
     */
    public Stats budget(int requests, int permits, int queue, Duration budget) throws Exception {
        return run("budget", requests, new Semaphore(permits + queue), budget.toMillis());
    }

    private Stats run(String mode, int requests, Semaphore gate, long budgetMillis)
            throws Exception {
        AtomicInteger ok = new AtomicInteger();
        AtomicInteger timeout = new AtomicInteger();
        AtomicInteger shed = new AtomicInteger();
        AtomicLong tokens = new AtomicLong();
        double[] latency = new double[requests];

        long wallStart = System.nanoTime();
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < requests; i++) {
                final int index = i;
                futures.add(pool.submit(() -> {
                    long start = System.nanoTime();
                    if (!acquire(gate, budgetMillis, start)) {
                        shed.incrementAndGet();
                        latency[index] = seconds(start);
                        return null;
                    }
                    try {
                        long remaining = budgetMillis < 0
                                ? deadline.toMillis()
                                : budgetMillis - (System.nanoTime() - start) / 1_000_000;
                        if (remaining <= 0) {
                            shed.incrementAndGet();
                            return null;
                        }
                        Future<Result> call = pool.submit(
                                () -> chat.generate(model, prompt, maxTokens));
                        try {
                            Result result = call.get(remaining, TimeUnit.MILLISECONDS);
                            ok.incrementAndGet();
                            tokens.addAndGet(result.tokens() + result.promptTokens());
                        } catch (java.util.concurrent.TimeoutException e) {
                            call.cancel(true);
                            timeout.incrementAndGet();
                        }
                    } finally {
                        gate.release();
                    }
                    latency[index] = seconds(start);
                    return null;
                }));
            }
            for (Future<?> future : futures) {
                future.get();
            }
        }
        double wall = (System.nanoTime() - wallStart) / 1e9;
        Arrays.sort(latency);
        return new Stats(mode, requests, ok.get(), timeout.get(), shed.get(),
                percentile(latency, 0.50), percentile(latency, 0.95), percentile(latency, 0.99),
                tokens.get(), wall);
    }

    private static boolean acquire(Semaphore gate, long budgetMillis, long startNanos) {
        try {
            if (budgetMillis < 0) {
                gate.acquire();
                return true;
            }
            long left = budgetMillis - (System.nanoTime() - startNanos) / 1_000_000;
            return left > 0 && gate.tryAcquire(left, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static double seconds(long startNanos) {
        return (System.nanoTime() - startNanos) / 1e9;
    }

    private static double percentile(double[] sorted, double p) {
        if (sorted.length == 0) {
            return 0;
        }
        int index = (int) Math.min(sorted.length - 1, Math.round(p * sorted.length) - 1);
        return sorted[Math.max(0, index)];
    }
}
