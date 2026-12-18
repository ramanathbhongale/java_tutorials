import java.util.concurrent.CountDownLatch;

public class Ep01 {
    static int count = 0;

    static int run(boolean synchronizedFix) throws Exception {
        count = 0;
        CountDownLatch start = new CountDownLatch(1);
        Thread[] workers = new Thread[4];
        for (int t = 0; t < workers.length; t++) {
            workers[t] = new Thread(() -> {
                try { start.await(); } catch (InterruptedException e) { return; }
                for (int i = 0; i < 100_000; i++) {
                    if (synchronizedFix) {
                        synchronized (Ep01.class) { count++; }
                    } else {
                        count++;
                    }
                }
            });
            workers[t].start();
        }
        start.countDown();
        for (Thread w : workers) w.join();
        return count;
    }

    public static void main(String[] args) throws Exception {
        System.out.println("no happens-before: " + run(false) + " of 400000");
        System.out.println("monitor edge:     " + run(true) + " of 400000");
    }
}
