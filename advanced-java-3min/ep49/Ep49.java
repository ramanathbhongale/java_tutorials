public class Ep49 {
    record Point(int x, int y) {}

    static long localSum(int n) {
        long s = 0;
        for (int i = 0; i < n; i++) {
            Point p = new Point(i, i + 1);
            s += p.x() + p.y();
        }
        return s;
    }

    static Point escaped = new Point(1, 2);

    public static void main(String[] args) {
        long t0 = System.nanoTime();
        long a = localSum(5_000_000);
        long cold = (System.nanoTime() - t0) / 1_000_000;
        for (int i = 0; i < 5; i++) a += localSum(5_000_000);
        long t1 = System.nanoTime();
        for (int i = 0; i < 5; i++) a += localSum(5_000_000);
        long warm = (System.nanoTime() - t1) / 1_000_000 / 5;
        System.out.println("local allocation cold: " + cold + " ms");
        System.out.println("local allocation warm: " + warm + " ms");
        System.out.println("escaped object retained: " + escaped);
        System.out.println("sum=" + a);
    }
}
