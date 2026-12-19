public class Ep60 {
    record Point(int x, int y) { }
    record Pair(Object a, Object b) { }

    // Old style: instanceof plus a blind cast of every component.
    static int manualLength(Object o) {
        if (o instanceof Pair p) {
            Point a = (Point) p.a();
            Point b = (Point) p.b();
            return (int) Math.hypot(a.x() - b.x(), a.y() - b.y());
        }
        return -1;
    }

    // Java 21: a nested record pattern destructures and type-checks at once.
    static int patternLength(Object o) {
        return switch (o) {
            case Pair(Point(int x1, int y1), Point(int x2, int y2)) ->
                (int) Math.hypot(x1 - x2, y1 - y2);
            default -> -1;
        };
    }

    public static void main(String[] args) {
        Object good = new Pair(new Point(0, 0), new Point(3, 4));
        Object bad = new Pair(new Point(0, 0), "not a point");

        System.out.println("manual cast, good pair:   " + manualLength(good));
        System.out.println("record pattern, good:     " + patternLength(good));
        try {
            System.out.println("manual cast, bad pair:    " + manualLength(bad));
        } catch (ClassCastException e) {
            System.out.println("manual cast, bad pair:    ClassCastException");
        }
        System.out.println("record pattern, bad pair: no match, returned "
                + patternLength(bad));
    }
}
