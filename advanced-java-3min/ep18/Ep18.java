import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicInteger;

public class Ep18 {
    static final int THREADS = 8;

    public static void main(String[] args) throws Exception {
        // Broken: check-then-put on a plain HashMap. All threads see a miss.
        Map<String, String> hashMap = new HashMap<>();
        AtomicInteger plainCreates = new AtomicInteger();
        CyclicBarrier allRead = new CyclicBarrier(THREADS);
        Thread[] threads = new Thread[THREADS];
        for (int i = 0; i < THREADS; i++) {
            threads[i] = new Thread(() -> {
                try {
                    if (hashMap.get("key") == null) {
                        allRead.await();
                        plainCreates.incrementAndGet();
                        hashMap.put("key", "value");
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();

        // Fixed: computeIfAbsent is atomic per key, so the mapping runs once.
        ConcurrentHashMap<String, String> concurrent = new ConcurrentHashMap<>();
        AtomicInteger creates = new AtomicInteger();
        CyclicBarrier start = new CyclicBarrier(THREADS);
        for (int i = 0; i < THREADS; i++) {
            threads[i] = new Thread(() -> {
                try {
                    start.await();
                } catch (Exception e) {
                    return;
                }
                concurrent.computeIfAbsent("key", k -> {
                    creates.incrementAndGet();
                    return "value";
                });
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();

        String nullKey;
        try {
            concurrent.put(null, "x");
            nullKey = "accepted";
        } catch (NullPointerException e) {
            nullKey = "NullPointerException";
        }

        System.out.println("HashMap check-then-put: " + plainCreates.get()
                + " creations for 1 key");
        System.out.println("ConcurrentHashMap.computeIfAbsent: " + creates.get()
                + " creation for 1 key");
        System.out.println("ConcurrentHashMap.put(null, ...): " + nullKey);
    }
}
