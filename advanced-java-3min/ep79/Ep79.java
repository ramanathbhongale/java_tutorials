import java.util.Locale;

public class Ep79 {
    static volatile long sink;

    static long work() {
        long sum = 0;
        for (int i = 0; i < 1_000_000; i++) {
            sum += (i * 31L) ^ (sum >>> 3);
        }
        return sum;
    }

    static long timedCall() {
        long t0 = System.nanoTime();
        sink = work();
        return System.nanoTime() - t0;
    }

    public static void main(String[] args) {
        long cold = timedCall();
        for (int i = 0; i < 40; i++) {
            sink = work();
        }
        long total = 0;
        int runs = 10;
        for (int i = 0; i < runs; i++) {
            total += timedCall();
        }
        double warmMs = total / (double) runs / 1_000_000.0;
        System.out.printf(Locale.ROOT, "cold one-shot call: %d ms%n", cold / 1_000_000);
        System.out.printf(Locale.ROOT, "warmed average:     %.3f ms%n", warmMs);
    }
}
