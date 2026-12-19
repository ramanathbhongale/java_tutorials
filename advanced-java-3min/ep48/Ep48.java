public class Ep48 {
    static long work(int n) {
        long s = 0;
        for (int i = 0; i < n; i++) s += i * 31L;
        return s;
    }

    public static void main(String[] args) {
        long t0 = System.nanoTime();
        long first = work(2_000_000);
        long coldMs = (System.nanoTime() - t0) / 1_000_000;
        long sink = first;
        for (int i = 0; i < 2000; i++) sink += work(2_000_000);
        long t1 = System.nanoTime();
        for (int i = 0; i < 20; i++) sink += work(2_000_000);
        long warmMs = (System.nanoTime() - t1) / 1_000_000;
        System.out.println("first call (interpreter/C1): " + coldMs + " ms");
        System.out.println("warmed call (C2):            " + warmMs / 20 + " ms");
        System.out.println("sink=" + sink);
    }
}
