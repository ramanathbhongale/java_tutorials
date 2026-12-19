import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;

public class Ep44 {
    static final int N = 2_000_000;
    static volatile long sink;

    static int add(int a, int b) {
        return a + b;
    }

    interface Op {
        long run() throws Throwable;
    }

    static long direct(int n) {
        long sum = 0;
        for (int i = 0; i < n; i++) sum += add(i, i & 1);
        return sum;
    }

    static long reflect(Method m, int n) throws ReflectiveOperationException {
        long sum = 0;
        for (int i = 0; i < n; i++) sum += (Integer) m.invoke(null, i, i & 1);
        return sum;
    }

    static long handle(MethodHandle h, int n) throws Throwable {
        long sum = 0;
        for (int i = 0; i < n; i++) sum += (int) h.invokeExact(i, i & 1);
        return sum;
    }

    static long best(Op op) throws Throwable {
        long best = Long.MAX_VALUE;
        for (int r = 0; r < 5; r++) {
            long start = System.nanoTime();
            sink ^= op.run();
            long elapsed = System.nanoTime() - start;
            if (elapsed < best) best = elapsed;
        }
        return best;
    }

    public static void main(String[] args) throws Throwable {
        Method m = Ep44.class.getDeclaredMethod("add", int.class, int.class);
        m.setAccessible(true);
        MethodHandle h = MethodHandles.lookup().findStatic(Ep44.class, "add",
            MethodType.methodType(int.class, int.class, int.class));

        for (int w = 0; w < 3; w++) {
            sink ^= direct(N);
            sink ^= reflect(m, N);
            sink ^= handle(h, N);
        }

        long d = best(() -> direct(N));
        long r = best(() -> reflect(m, N));
        long mh = best(() -> handle(h, N));
        System.out.printf("direct:       %.2f ns/op%n", d / (double) N);
        System.out.printf("reflection:   %.2f ns/op%n", r / (double) N);
        System.out.printf("methodHandle: %.2f ns/op%n", mh / (double) N);
    }
}
