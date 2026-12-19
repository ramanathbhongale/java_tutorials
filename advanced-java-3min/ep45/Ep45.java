import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.WrongMethodTypeException;
import java.lang.reflect.Method;

public class Ep45 {
    static final int N = 200_000;
    static volatile long sink;

    static int add(int a, int b) {
        return a + b;
    }

    interface Op {
        long run() throws Throwable;
    }

    static long lookupEveryCall(int n) throws Throwable {
        long sum = 0;
        for (int i = 0; i < n; i++) {
            Method m = Ep45.class.getDeclaredMethod("add", int.class, int.class);
            sum += (Integer) m.invoke(null, i, i & 1);
        }
        return sum;
    }

    static long reuseHandle(MethodHandle h, int n) throws Throwable {
        long sum = 0;
        for (int i = 0; i < n; i++) sum += (int) h.invokeExact(i, i & 1);
        return sum;
    }

    static long best(Op op) throws Throwable {
        long best = Long.MAX_VALUE;
        for (int r = 0; r < 3; r++) {
            long start = System.nanoTime();
            sink ^= op.run();
            long elapsed = System.nanoTime() - start;
            if (elapsed < best) best = elapsed;
        }
        return best;
    }

    public static void main(String[] args) throws Throwable {
        MethodHandle h = MethodHandles.lookup().findStatic(Ep45.class, "add",
            MethodType.methodType(int.class, int.class, int.class));
        sink ^= lookupEveryCall(N);
        sink ^= reuseHandle(h, N);

        long bad = best(() -> lookupEveryCall(N));
        long good = best(() -> reuseHandle(h, N));
        System.out.printf("lookup every call:        %.2f ns/op%n", bad / (double) N);
        System.out.printf("lookup once, invoke many: %.2f ns/op%n", good / (double) N);

        try {
            int x = (int) h.invokeExact(1.5, 1);
            System.out.println("wrong type invokeExact: accepted " + x);
        } catch (WrongMethodTypeException e) {
            System.out.println("wrong type invokeExact: WrongMethodTypeException");
        }
    }
}
