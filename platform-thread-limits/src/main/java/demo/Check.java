package demo;

public final class Check {

    private Check() {
    }

    public static void main(String[] args) throws Exception {
        Demo.Result result = Demo.run(4, 32, 200);

        if (result.completed() != result.requests()) {
            throw new AssertionError("expected all requests to finish");
        }
        if (result.maxConcurrent() != result.poolSize()) {
            throw new AssertionError("expected exactly " + result.poolSize()
                    + " concurrent tasks, found " + result.maxConcurrent());
        }
        if (result.maxQueueWaitMs() < 100) {
            throw new AssertionError("expected queued work, max wait was "
                    + result.maxQueueWaitMs() + " ms");
        }
        if (result.elapsedMs() < 1_000) {
            throw new AssertionError("expected the pool to take multiple waves");
        }

        System.out.println("CHECK OK: 32 requests, 4 platform threads, queued work observed");
    }
}
