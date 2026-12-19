import java.util.concurrent.CountDownLatch;

public class Ep25 {
    static class MutablePoint {
        int x, y;

        MutablePoint(int x, int y) {
            this.x = x;
            this.y = y;
        }

        void move(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    record Point(int x, int y) { }

    public static void main(String[] args) throws Exception {
        MutablePoint p = new MutablePoint(1, 1);
        CountDownLatch half = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(1);
        Thread reader = new Thread(() -> {
            try {
                int x = p.x;
                half.countDown();
                done.await();
                int y = p.y;
                System.out.println("mutable pair read: (" + x + "," + y + ")");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        reader.start();
        half.await();
        p.move(2, 2);
        done.countDown();
        reader.join();

        Point a = new Point(1, 1);
        Point b = new Point(2, 2);
        System.out.println("record original: " + a + ", new value: " + b);
        System.out.println("same object? " + (a == b));
    }
}
