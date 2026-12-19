import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;

public class Ep37 {
    static final Map<Integer, byte[]> CACHE = new HashMap<>();
    static final int N = 20_000;

    static boolean collected(WeakReference<?> ref, int tries) {
        for (int i = 0; i < tries && ref.get() != null; i++) {
            System.gc();
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return ref.get() == null;
    }

    static WeakReference<byte[]> fillStaticCache() {
        WeakReference<byte[]> sample = null;
        for (int i = 0; i < N; i++) {
            byte[] value = new byte[1024];
            CACHE.put(i, value);
            if (i == 0) sample = new WeakReference<>(value);
        }
        return sample;
    }

    static WeakReference<byte[]> fillLocalCache() {
        Map<Integer, byte[]> cache = new HashMap<>();
        WeakReference<byte[]> sample = null;
        for (int i = 0; i < N; i++) {
            byte[] value = new byte[1024];
            cache.put(i, value);
            if (i == 0) sample = new WeakReference<>(value);
        }
        cache.clear();
        return sample;
    }

    public static void main(String[] args) {
        WeakReference<byte[]> leaked = fillStaticCache();
        boolean leakedCollected = collected(leaked, 10);
        System.out.println("static map: entries=" + CACHE.size()
            + ", sample collected=" + leakedCollected);

        WeakReference<byte[]> local = fillLocalCache();
        boolean localCollected = collected(local, 50);
        System.out.println("local cache: entries=0, sample collected=" + localCollected);
    }
}
