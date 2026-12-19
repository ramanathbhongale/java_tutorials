import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public class Ep14 {
    static final Function<String, CompletableFuture<String>> loadProfile =
            id -> CompletableFuture.supplyAsync(() -> id.toUpperCase() + " profile");

    public static void main(String[] args) {
        CompletableFuture<String> userId = CompletableFuture.completedFuture("ada");

        // Broken: thenApply wraps the returned stage, so the result is nested.
        CompletableFuture<CompletableFuture<String>> nested =
                userId.thenApply(loadProfile);
        Object stillWrapped = nested.join();
        System.out.println("thenApply:   join() gives "
                + stillWrapped.getClass().getSimpleName()
                + ", value needs a second join: " + nested.join().join());

        // Fixed: thenCompose flattens the stage into one CompletableFuture<String>.
        CompletableFuture<String> flat = userId.thenCompose(loadProfile);
        System.out.println("thenCompose: join() gives " + flat.join());

        // thenApply is still right for a plain value-to-value mapping.
        CompletableFuture<Integer> length = userId.thenApply(String::length);
        System.out.println("thenApply map: " + length.join() + " (length of ada)");
    }
}
