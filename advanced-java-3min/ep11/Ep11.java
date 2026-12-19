import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Ep11 {
    static void run(String name, ThreadPoolExecutor pool) throws Exception {
        AtomicInteger ran = new AtomicInteger();
        AtomicInteger onMain = new AtomicInteger();
        int rejected = 0;
        for (int i = 0; i < 3; i++) {
            try {
                pool.execute(() -> {
                    ran.incrementAndGet();
                    if (Thread.currentThread().getName().equals("main")) onMain.incrementAndGet();
                    try { Thread.sleep(300); } catch (InterruptedException e) { }
                });
            } catch (RejectedExecutionException e) {
                rejected++;
            }
        }
        pool.shutdown();
        pool.awaitTermination(2, TimeUnit.SECONDS);
        System.out.println(name + ": rejected=" + rejected + " ran=" + ran.get()
                + " ran-on-caller=" + onMain.get());
    }

    public static void main(String[] args) throws Exception {
        run("abort     ", new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(1), new ThreadPoolExecutor.AbortPolicy()));
        run("caller-run", new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(1), new ThreadPoolExecutor.CallerRunsPolicy()));
        run("discard   ", new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(1), new ThreadPoolExecutor.DiscardPolicy()));
    }
}
