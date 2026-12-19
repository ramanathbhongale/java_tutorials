import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Ep26 {
    static final int THREADS = 8;
    static final int ROUNDS = 20_000;
    static final String TEXT = "2026-01-01";
    static final long EXPECTED = LocalDate.parse(TEXT)
            .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();

    static int runSharedOld() throws Exception {
        SimpleDateFormat shared = new SimpleDateFormat("yyyy-MM-dd");
        shared.setLenient(false);
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> jobs = new ArrayList<>();
        for (int t = 0; t < THREADS; t++) {
            jobs.add(pool.submit(() -> {
                start.await();
                int bad = 0;
                for (int i = 0; i < ROUNDS; i++) {
                    try {
                        Date d = shared.parse(TEXT);
                        if (d.getTime() != EXPECTED) bad++;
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
        return bad;
    }

    static int runSharedNew() throws Exception {
        DateTimeFormatter shared = DateTimeFormatter.ISO_LOCAL_DATE;
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> jobs = new ArrayList<>();
        for (int t = 0; t < THREADS; t++) {
            jobs.add(pool.submit(() -> {
                start.await();
                int bad = 0;
                for (int i = 0; i < ROUNDS; i++) {
                    try {
                        LocalDate d = LocalDate.parse(TEXT, shared);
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
        return bad;
    }

    public static void main(String[] args) throws Exception {
        int oldBad = runSharedOld();
        System.out.println("shared SimpleDateFormat: " + oldBad
                + " wrong or failed of " + (THREADS * ROUNDS));
        int newBad = runSharedNew();
        System.out.println("shared DateTimeFormatter: " + newBad
                + " wrong or failed of " + (THREADS * ROUNDS));
    }
}
