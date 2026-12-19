public class Ep59 {
    sealed interface Shape permits Circle, Square, Triangle { }
    record Circle(double r) implements Shape { }
    record Square(double s) implements Shape { }
    record Triangle(double b, double h) implements Shape { }

    static int misses = 0;

    // Old style: an if-else chain. The compiler cannot see the gap.
    static double ifElse(Object o) {
        if (o instanceof Circle c) return Math.PI * c.r() * c.r();
        if (o instanceof Square s) return s.s() * s.s();
        misses++;
        return -1.0;
    }

    // Java 21: exhaustive pattern switch. No default branch.
    static double exhaustive(Shape shape) {
        return switch (shape) {
            case Circle c -> Math.PI * c.r() * c.r();
            case Square s -> s.s() * s.s();
            case Triangle t -> 0.5 * t.b() * t.h();
        };
    }

    public static void main(String[] args) {
        Shape[] shapes = { new Circle(1), new Square(2), new Triangle(2, 1) };

        double oldTotal = 0;
        for (Shape s : shapes) oldTotal += ifElse(s);
        double newTotal = 0;
        for (Shape s : shapes) newTotal += exhaustive(s);

        System.out.printf("if-else chain: total %.3f, unhandled %d (returned -1.0)%n",
                          oldTotal, misses);
        System.out.printf("exhaustive:    total %.3f, unhandled 0%n", newTotal);
        System.out.println("permitted subtypes="
                + Shape.class.getPermittedSubclasses().length
                + ", cases=3, default not needed");
    }
}
