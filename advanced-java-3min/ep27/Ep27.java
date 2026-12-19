import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Ep27 {
    public static void main(String[] args) throws Exception {
        DateTimeFormatter shared = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        int threads = 8;
        int rounds = 20_000;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> jobs = new ArrayList<>();
        for (int t = 0; t < threads; t++) {
            jobs.add(pool.submit(() -> {
                start.await();
                int bad = 0;
                for (int i = 0; i < rounds; i++) {
                    try {
                        LocalDate d = LocalDate.parse("2026-01-01", shared);
                        if (!d.equals(LocalDate.of(2026, 1, 1))) bad++;
                    } catch (Exception e) {
                        bad++;
                    }
                }
                return bad;
            }));
        }
        start.countDown();
        int bad = 0;
        for (Future<Integer> job : jobs) bad += job.get();
        pool.shutdown();
        System.out.println("shared formatter: " + bad
                + " wrong or failed of " + (threads * rounds));

        LocalDate d = LocalDate.of(2026, 1, 1);
        LocalDate e = d.plusDays(1);
        System.out.println("plusDays: " + d + " -> " + e
                + ", original still " + d);
        System.out.println("same object? " + (d == e));
    }
}
