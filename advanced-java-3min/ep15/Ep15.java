import java.util.List;
import java.util.concurrent.CompletableFuture;

public class Ep15 {
    static CompletableFuture<String> answer(String name, long delayMs) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return name;
        });
    }

    public static void main(String[] args) {
        CompletableFuture.runAsync(() -> {}).join();

        // anyOf: completes with the first stage to finish, here "fast".
        long t0 = System.nanoTime();
        CompletableFuture<String> fast1 = answer("fast", 50);
        CompletableFuture<String> slow1 = answer("slow", 200);
        Object any = CompletableFuture.anyOf(fast1, slow1).join();
        long anyMs = (System.nanoTime() - t0) / 1_000_000;

        // allOf: waits for every stage, but its own result is Void (null).
        t0 = System.nanoTime();
        CompletableFuture<String> a = answer("fast", 50);
        CompletableFuture<String> b = answer("slow", 200);
        Object all = CompletableFuture.allOf(a, b).join();
        long allMs = (System.nanoTime() - t0) / 1_000_000;
        List<String> collected = List.of(a.join(), b.join());

        System.out.println("anyOf: " + any + " after " + anyMs + " ms");
        System.out.println("allOf: join() returned " + all + " after " + allMs + " ms");
        System.out.println("allOf results collected with join(): " + collected);
    }
}
