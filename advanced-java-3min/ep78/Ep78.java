public class Ep78 {
    static class Shared {
        volatile long a;
        volatile long b;
    }

    static class Padded {
        long p0, p1, p2, p3, p4, p5, p6;
        volatile long a;
        long q0, q1, q2, q3, q4, q5, q6;
        volatile long b;
        long r0, r1, r2, r3, r4, r5, r6;
    }

    static long time(Runnable first, Runnable second) throws Exception {
        Thread t0 = new Thread(first);
        Thread t1 = new Thread(second);
        long start = System.nanoTime();
        t0.start();
        t1.start();
        t0.join();
        t1.join();
        return (System.nanoTime() - start) / 1_000_000;
    }

    public static void main(String[] args) throws Exception {
        int iters = 5_000_000;
        Shared shared = new Shared();
        Padded padded = new Padded();

        time(() -> {
            for (int i = 0; i < 50_000; i++) {
                shared.a++;
            }
        }, () -> {
            for (int i = 0; i < 50_000; i++) {
                shared.b++;
            }
        });
        time(() -> {
            for (int i = 0; i < 50_000; i++) {
                padded.a++;
            }
        }, () -> {
            for (int i = 0; i < 50_000; i++) {
                padded.b++;
            }
        });

        long sharedMs = time(() -> {
            for (int i = 0; i < iters; i++) {
                shared.a++;
            }
        }, () -> {
            for (int i = 0; i < iters; i++) {
                shared.b++;
            }
        });

        long paddedMs = time(() -> {
            for (int i = 0; i < iters; i++) {
                padded.a++;
            }
        }, () -> {
            for (int i = 0; i < iters; i++) {
                padded.b++;
            }
        });

        long ops = 2L * iters;
        System.out.println("broken: 2 volatile longs on one cache line: "
                + sharedMs + " ms, " + (sharedMs * 1_000_000 / ops) + " ns/op");
        System.out.println("fixed:  2 volatile longs 64 bytes apart: "
                + paddedMs + " ms, " + (paddedMs * 1_000_000 / ops) + " ns/op");
        System.out.println("speedup: " + String.format("%.1f", (double) sharedMs / paddedMs) + "x");
        System.out.println("checks:  " + shared.a + " " + shared.b
                + " " + padded.a + " " + padded.b);
    }
}
