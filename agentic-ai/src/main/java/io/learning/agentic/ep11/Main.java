package io.learning.agentic.ep11;

import java.util.List;
import java.util.concurrent.Callable;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep11.Main */
public final class Main {

    public static void main(String[] args) throws Exception {
        runsReadsConcurrently();
        failureCancelsSiblings();
        System.out.println("ep11 self-check passed");
    }

    private static void runsReadsConcurrently() {
        try (var fanOut = new FanOut()) {
            List<Callable<String>> reads = List.of(
                    () -> slow("logs"), () -> slow("deploys"), () -> slow("owners"));
            long start = System.nanoTime();
            var results = fanOut.readAll(reads);
            long millis = (System.nanoTime() - start) / 1_000_000;

            assert results.equals(List.of("logs", "deploys", "owners")) : results;
            assert millis < 450 : "three 200 ms reads must overlap, took " + millis + " ms";
        }
    }

    private static void failureCancelsSiblings() {
        try (var fanOut = new FanOut()) {
            var reads = List.<Callable<String>>of(
                    () -> slow("ok"),
                    () -> {
                        throw new IllegalStateException("tool exploded");
                    });
            try {
                fanOut.readAll(reads);
                throw new AssertionError("a failed branch must fail the step");
            } catch (IllegalStateException expected) {
                assert expected.getMessage().contains("tool exploded") : expected.getMessage();
            }
        }
    }

    private static String slow(String name) {
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return name;
    }

    private Main() {
    }
}
