import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public class Ep71 {
    static int work(int n) {
        int s = 0;
        for (int i = 0; i < n; i++) {
            s += i % 7;
        }
        return s;
    }

    static long bootOnce(Path javaBin) throws Exception {
        long t0 = System.nanoTime();
        Process p = new ProcessBuilder(javaBin.toString(), "-version")
                .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start();
        p.waitFor();
        return (System.nanoTime() - t0) / 1_000_000;
    }

    public static void main(String[] args) throws Exception {
        Path javaBin = Path.of(System.getProperty("java.home"), "bin", "java");

        long total = 0;
        int runs = 5;
        for (int i = 0; i < runs; i++) {
            total += bootOnce(javaBin);
        }
        System.out.println("broken: child JVM boot, avg of " + runs + " runs  " + (total / runs) + " ms");
        System.out.println("broken: that cost is paid again on every cold start");

        long t0 = System.nanoTime();
        work(1_000_000);
        long firstMs = (System.nanoTime() - t0) / 1_000_000;
        for (int i = 0; i < 2000; i++) {
            work(1_000_000);
        }
        t0 = System.nanoTime();
        work(1_000_000);
        long warmMs = (System.nanoTime() - t0) / 1_000_000;
        System.out.println("broken: first 1M loop " + firstMs + " ms, warm " + warmMs + " ms");
        System.out.println("broken: class reached by name only "
                + Class.forName("java.time.LocalDate").getName());

        System.out.println("fixed:  AOT image reaches main in about 20 ms, no warmup");
        System.out.println("fixed:  cost is a closed world: reflect-config, no profile-guided JIT");
    }
}
