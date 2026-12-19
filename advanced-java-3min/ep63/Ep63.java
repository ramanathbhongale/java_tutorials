import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class Ep63 {
    // The hack people write: a shared buffer inside a lambda.
    static List<List<Integer>> mapHack(List<Integer> in, int size) {
        List<List<Integer>> out = new ArrayList<>();
        List<Integer> buf = new ArrayList<>();
        in.stream().map(v -> {
            buf.add(v);
            if (buf.size() == size) {
                out.add(List.copyOf(buf));
                buf.clear();
            }
            return v;
        }).toList();
        return out;                        // the tail is lost
    }

    // JDK 21 stand-in for a fixed-window gatherer: a plain loop.
    static List<List<Integer>> windowFixed(List<Integer> in, int size) {
        List<List<Integer>> out = new ArrayList<>();
        List<Integer> buf = new ArrayList<>();
        for (int v : in) {
            buf.add(v);
            if (buf.size() == size) {
                out.add(List.copyOf(buf));
                buf.clear();
            }
        }
        if (!buf.isEmpty()) out.add(List.copyOf(buf));
        return out;
    }

    public static void main(String[] args) {
        List<Integer> in = List.of(1, 2, 3, 4, 5);

        long gatherOps = Arrays.stream(Stream.class.getMethods())
                .filter(m -> m.getName().equals("gather")).count();
        System.out.println("JDK " + Runtime.version().feature()
                + " Stream methods named gather: " + gatherOps);

        System.out.println("buffer inside map: " + mapHack(in, 2) + ", tail lost");
        System.out.println("window loop:       " + windowFixed(in, 2));
        System.out.println("windows kept: " + windowFixed(in, 2).size()
                + ", JDK 24 adds Stream.gather (JEP 485)");
    }
}
