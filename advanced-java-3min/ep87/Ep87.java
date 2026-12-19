import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class Ep87 {
    static final AtomicInteger racyBuilt = new AtomicInteger();
    static final AtomicInteger dclBuilt = new AtomicInteger();
    static final AtomicInteger holderBuilt = new AtomicInteger();
    static int threads = 8;

    static class RacyLazy {
        static RacyLazy instance;
        final int value;
        RacyLazy() {
            pause();
            value = 42;
            racyBuilt.incrementAndGet();
        }
        static RacyLazy get() {
            RacyLazy local = instance;
            if (local == null) {
                local = new RacyLazy();
                instance = local;
            }
            return local;
        }
    }

    static class VolatileDcl {
        static volatile VolatileDcl instance;
        final int value;
        VolatileDcl() {
            pause();
            value = 42;
            dclBuilt.incrementAndGet();
        }
        static VolatileDcl get() {
            VolatileDcl local = instance;
            if (local == null) {
                synchronized (VolatileDcl.class) {
                    local = instance;
                    if (local == null) {
                        local = new VolatileDcl();
                        instance = local;
                    }
                }
            }
            return local;
        }
    }

    static class Holder {
        static final Holder INSTANCE = new Holder();
        final int value = 42;
        Holder() {
            pause();
            holderBuilt.incrementAndGet();
        }
        static Holder get() {
            return INSTANCE;
        }
    }

    static void pause() {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static Object[] hitAll(java.util.function.Supplier<Object> supplier) throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        Object[] got = new Object[threads];
        Thread[] workers = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            int idx = i;
            workers[i] = new Thread(() -> {
                try {
                    start.await();
                } catch (InterruptedException e) {
                    return;
                }
                got[idx] = supplier.get();
            });
            workers[i].start();
        }
        start.countDown();
        for (Thread w : workers) w.join();
        return got;
    }

    static int distinct(Object[] objects) {
        Set<Object> unique = new HashSet<>();
        for (Object o : objects) unique.add(o);
        return unique.size();
    }

    public static void main(String[] args) throws Exception {
        System.out.println("racy lazy init: instances=" + distinct(hitAll(() -> RacyLazy.get()))
                + ", constructions=" + racyBuilt.get());
        System.out.println("volatile DCL : instances=" + distinct(hitAll(() -> VolatileDcl.get()))
                + ", constructions=" + dclBuilt.get()
                + ", value=" + VolatileDcl.get().value);
        System.out.println("static holder: instances=" + distinct(hitAll(() -> Holder.get()))
                + ", constructions=" + holderBuilt.get()
                + ", value=" + Holder.get().value);
    }
}
