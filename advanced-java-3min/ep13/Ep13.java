import java.util.concurrent.CompletableFuture;

public class Ep13 {
    static String load(String id) {
        try {
            Thread.sleep(120);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return " item-" + id + " ";
    }

    public static void main(String[] args) {
        // Broken: blocking, one load after another on the main thread.
        long t0 = System.nanoTime();
        String a = load("a").trim();
        String b = load("b").trim();
        String c = load("c").trim();
        long sequential = (System.nanoTime() - t0) / 1_000_000;

        // Warm the common pool so timing reflects composition, not startup.
        CompletableFuture.runAsync(() -> {}).join();

        // Fixed: start all three loads, chain a trim to each, then combine.
        t0 = System.nanoTime();
        CompletableFuture<String> fa = CompletableFuture
                .supplyAsync(() -> load("a")).thenApply(String::trim);
        CompletableFuture<String> fb = CompletableFuture
                .supplyAsync(() -> load("b")).thenApply(String::trim);
        CompletableFuture<String> fc = CompletableFuture
                .supplyAsync(() -> load("c")).thenApply(String::trim);
        CompletableFuture.allOf(fa, fb, fc).join();
        String results = fa.join() + ", " + fb.join() + ", " + fc.join();

        // Failure is a stage too: exceptionally turns it into a fallback value.
        String fallback = CompletableFuture.<String>supplyAsync(() -> {
            throw new IllegalStateException("service down");
        }).exceptionally(ex -> "fallback").join();
        long composed = (System.nanoTime() - t0) / 1_000_000;

        System.out.println("sequential: " + sequential
                + " ms, 3 loads one after another on main thread");
        System.out.println("composed:   " + composed + " ms, results=" + results);
        System.out.println("failure:    exceptionally -> " + fallback);
    }
}
