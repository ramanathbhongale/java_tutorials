package io.learning.agentic.ep11;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Read tools fan out, write tools stay serial, and the step does not return
 * until every branch finished or was cancelled.
 *
 * <p>Virtual threads make blocking cheap, so this stays readable. The structured
 * concurrency preview replaces the try/finally with a scope; the contract is the
 * same, so the swap is local to this class.
 */
public final class FanOut implements AutoCloseable {

    private final ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor();

    public <T> List<T> readAll(List<Callable<T>> reads) {
        List<Future<T>> futures = new ArrayList<>();
        try {
            for (Callable<T> read : reads) {
                futures.add(pool.submit(read));
            }
            List<T> results = new ArrayList<>(futures.size());
            for (Future<T> future : futures) {
                results.add(future.get());
            }
            return List.copyOf(results);
        } catch (ExecutionException | InterruptedException failure) {
            // Do not leave siblings running: that is the leak this class exists to stop.
            futures.forEach(f -> f.cancel(true));
            Thread.currentThread().interrupt();
            throw new IllegalStateException("fan-out failed: " + failure.getMessage(), failure);
        }
    }

    @Override
    public void close() {
        pool.shutdown();
    }
}
