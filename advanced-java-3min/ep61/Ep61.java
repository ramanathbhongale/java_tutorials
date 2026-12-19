public class Ep61 {
    sealed interface Shape permits Circle, Square { }
    record Circle(double r) implements Shape { }
    record Square(double s) implements Shape { }

    // No null case: a null selector throws NullPointerException.
    static double area(Shape s) {
        return switch (s) {
            case Circle c -> Math.PI * c.r() * c.r();
            case Square q -> q.s() * q.s();
        };
    }

    // case null handles the selector before any pattern is tried.
    static double areaNullSafe(Shape s) {
        return switch (s) {
            case null -> 0.0;
            case Circle c -> Math.PI * c.r() * c.r();
            case Square q -> q.s() * q.s();
        };
    }

    public static void main(String[] args) {
        Shape[] shapes = { new Circle(1), null, new Square(2) };

        double total = 0;
        try {
            for (Shape s : shapes) total += area(s);
            System.out.printf("no case null: total %.3f%n", total);
        } catch (NullPointerException e) {
            System.out.println("no case null: NullPointerException at index 1");
        }

        double safe = 0;
        for (Shape s : shapes) safe += areaNullSafe(s);
        System.out.printf("case null:    null counted as 0.0, total %.3f%n", safe);
        System.out.println("case null, default -> is legal and must come last");
    }
}
