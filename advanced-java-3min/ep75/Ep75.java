import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

public class Ep75 {
    static CompletableFuture<Integer> failing() {
        return CompletableFuture.supplyAsync(() -> {
            throw new IllegalStateException("boom");
        });
    }

    public static void main(String[] args) {
        CompletableFuture<Integer> silent = failing();
        silent.thenAccept(v -> System.out.println("  consumer saw " + v));
        System.out.println("broken: no handler, so the failed stage stays silent");

        try {
            silent.join();
        } catch (CompletionException e) {
            System.out.println("broken: join throws " + e.getClass().getSimpleName()
                    + " wrapping " + e.getCause().getClass().getSimpleName()
                    + ": " + e.getCause().getMessage());
        }

        int recovered = failing().exceptionally(e -> -1).join();
        System.out.println("fixed:  exceptionally -> " + recovered);

        String handled = failing()
                .handle((v, e) -> e == null ? "ok " + v : "handled " + e.getCause().getMessage())
                .join();
        System.out.println("fixed:  handle -> " + handled);

        int seen = failing()
                .whenComplete((v, e) -> System.out.println("  whenComplete saw "
                        + e.getCause().getMessage()))
                .exceptionally(e -> -2)
                .join();
        System.out.println("fixed:  whenComplete then recover -> " + seen);
    }
}
