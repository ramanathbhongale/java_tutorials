import java.lang.ref.SoftReference;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

public class Ep38 {
    static class Key {}

    static Object strongKeep;
    static SoftReference<byte[]> soft;
    static WeakReference<byte[]> weak;

    static void makeRefs() {
        byte[] kept = new byte[1_000_000];
        byte[] softOnly = new byte[1_000_000];
        byte[] weakOnly = new byte[1_000_000];
        strongKeep = kept;
        soft = new SoftReference<>(softOnly);
        weak = new WeakReference<>(weakOnly);
    }

    static void gcUntilCleared(WeakReference<?> ref) {
        for (int i = 0; i < 50 && ref.get() != null; i++) {
            System.gc();
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public static void main(String[] args) {
        makeRefs();
        gcUntilCleared(weak);
        System.out.println("after GC: strong=" + (strongKeep != null)
            + ", soft=" + (soft.get() != null) + ", weak=" + (weak.get() != null));

        strongKeep = null;
        System.gc();
        System.out.println("after dropping strong: strong=" + (strongKeep != null)
            + ", soft=" + (soft.get() != null));

        Map<Key, byte[]> strongMap = new HashMap<>();
        Map<Key, byte[]> weakMap = new WeakHashMap<>();
        Key strongKey = new Key();
        Key weakKey = new Key();
        strongMap.put(strongKey, new byte[1024]);
        weakMap.put(weakKey, new byte[1024]);
        WeakReference<Key> keyRef = new WeakReference<>(weakKey);
        strongKey = null;
        weakKey = null;
        gcUntilCleared(keyRef);
        System.out.println("strong HashMap size=" + strongMap.size()
            + ", WeakHashMap size=" + weakMap.size());
    }
}
