import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Ep62 {
    public static void main(String[] args) {
        List<Integer> list = new ArrayList<>(List.of(1, 2, 3));

        // Old style: index math plus a reversed copy.
        List<Integer> copy = new ArrayList<>(list);
        Collections.reverse(copy);
        int firstOld = list.get(0);
        int lastOld = list.get(list.size() - 1);
        System.out.println("index math:   first " + firstOld + ", last " + lastOld
                + ", copy " + copy);

        // Java 21: SequencedCollection gives first, last and a reversed view.
        int first = list.getFirst();
        int last = list.getLast();
        List<Integer> view = list.reversed();
        System.out.println("sequenced:    first " + first + ", last " + last
                + ", view " + view);

        list.add(4);
        System.out.println("after add(4): copy " + copy + " is stale, list " + list);
        list.add(5);
        System.out.println("after add(5): reversed view " + view + " follows the list");
    }
}
