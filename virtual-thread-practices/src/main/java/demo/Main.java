package demo;

/**
 * Runs one scenario per JVM, because {@code jdk.virtualThreadScheduler.parallelism}
 * is read once at startup.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        String mode = args.length > 0 ? args[0] : "all";
        switch (mode) {
            case "sync" -> System.out.printf("MONITOR elapsed=%d%n", Pinning.monitor());
            case "lock" -> System.out.printf("REENTRANT elapsed=%d%n", Pinning.reentrant());
            case "fanout" -> print(FanOut.unbounded());
            case "fanout-bounded" -> print(FanOut.bounded());
            default -> {
                System.out.printf("MONITOR elapsed=%d%n", Pinning.monitor());
                System.out.printf("REENTRANT elapsed=%d%n", Pinning.reentrant());
                print(FanOut.unbounded());
                print(FanOut.bounded());
            }
        }
    }

    private static void print(FanOut.Result result) {
        System.out.printf("FANOUT calls=%d peak=%d elapsed=%d%n",
                result.calls(), result.peak(), result.elapsedMs());
    }
}
