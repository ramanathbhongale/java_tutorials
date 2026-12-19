import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Ep19 {
    public static void main(String[] args) {
        // ArrayList: iterator sees the modification and fails fast.
        List<String> plain = new ArrayList<>(List.of("a", "b"));
        Iterator<String> plainIt = plain.iterator();
        plain.add("c");
        String plainResult;
        try {
            plainIt.next();
            plainIt.next();
            plainResult = "no exception";
        } catch (ConcurrentModificationException e) {
            plainResult = "ConcurrentModificationException";
        }

        // CopyOnWriteArrayList: iterator holds the old array, untouched.
        CopyOnWriteArrayList<String> cow =
                new CopyOnWriteArrayList<>(List.of("a", "b"));
        Iterator<String> cowIt = cow.iterator();
        cow.add("c");
        int seen = 0;
        while (cowIt.hasNext()) {
            cowIt.next();
            seen++;
        }

        // The price: every add copies the whole array.
        int n = 10_000;
        long t0 = System.nanoTime();
        List<Integer> arrayList = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            arrayList.add(i);
        }
        long arrayMs = (System.nanoTime() - t0) / 1_000_000;

        t0 = System.nanoTime();
        CopyOnWriteArrayList<Integer> copyList = new CopyOnWriteArrayList<>();
        for (int i = 0; i < n; i++) {
            copyList.add(i);
        }
        long copyMs = (System.nanoTime() - t0) / 1_000_000;

        System.out.println("ArrayList iterator after add: " + plainResult);
        System.out.println("CopyOnWriteArrayList iterator after add: saw " + seen
                + " of " + cow.size() + " elements, no exception");
        System.out.println("add " + n + " elements: ArrayList " + arrayMs
                + " ms, CopyOnWriteArrayList " + copyMs + " ms");
    }
}
