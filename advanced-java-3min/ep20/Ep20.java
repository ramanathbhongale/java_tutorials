import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class Ep20 {
    public static void main(String[] args) throws Exception {
        // Unbounded LinkedBlockingQueue: producer never waits, backlog piles up.
        LinkedBlockingQueue<String> unbounded = new LinkedBlockingQueue<>();
        long t0 = System.nanoTime();
        for (int i = 0; i < 5; i++) {
            unbounded.put("msg-" + i);
        }
        long unboundedMs = (System.nanoTime() - t0) / 1_000_000;

        // Bounded ArrayBlockingQueue: producer blocks when the array is full.
        ArrayBlockingQueue<String> bounded = new ArrayBlockingQueue<>(2);
        AtomicInteger maxSize = new AtomicInteger();
        long[] producerMs = new long[1];
        Thread producer = new Thread(() -> {
            try {
                long p0 = System.nanoTime();
                for (int i = 0; i < 5; i++) {
                    bounded.put("msg-" + i);
                    maxSize.accumulateAndGet(bounded.size(), Math::max);
                }
                producerMs[0] = (System.nanoTime() - p0) / 1_000_000;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        Thread consumer = new Thread(() -> {
            try {
                for (int i = 0; i < 5; i++) {
                    Thread.sleep(40);
                    bounded.take();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        producer.start();
        consumer.start();
        producer.join();
        consumer.join();

        // SynchronousQueue: no storage at all, put waits for a matching take.
        SynchronousQueue<String> handoff = new SynchronousQueue<>();
        long[] handoffMs = new long[1];
        Thread sender = new Thread(() -> {
            try {
                long h0 = System.nanoTime();
                handoff.put("msg");
                handoffMs[0] = (System.nanoTime() - h0) / 1_000_000;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        sender.start();
        Thread.sleep(80);
        handoff.take();
        sender.join();

        System.out.println("LinkedBlockingQueue(): 5 puts in " + unboundedMs
                + " ms, size grew to " + unbounded.size());
        System.out.println("ArrayBlockingQueue(2): 5 puts, max size " + maxSize.get()
                + ", producer waited " + producerMs[0] + " ms");
        System.out.println("SynchronousQueue: put waited " + handoffMs[0]
                + " ms for handoff");
    }
}
