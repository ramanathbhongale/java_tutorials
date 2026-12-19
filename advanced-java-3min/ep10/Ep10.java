import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class Ep10 {
    public static void main(String[] args) throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch twoStarted = new CountDownLatch(2);
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                2, 8, 60, TimeUnit.SECONDS, new ArrayBlockingQueue<>(4));
        for (int i = 0; i < 2; i++) {
            pool.execute(() -> {
                twoStarted.countDown();
                try { release.await(); } catch (InterruptedException e) { }
            });
        }
        twoStarted.await();
        for (int i = 0; i < 4; i++) pool.execute(() -> { });
        System.out.println("after 6 submits: pool=" + pool.getPoolSize()
                + " queue=" + pool.getQueue().size());
        for (int i = 0; i < 4; i++) pool.execute(() -> { });
        Thread.sleep(100);
        System.out.println("after 10 submits: pool=" + pool.getPoolSize()
                + " queue=" + pool.getQueue().size());
        release.countDown();
        pool.shutdown();
        pool.awaitTermination(2, TimeUnit.SECONDS);
    }
}
