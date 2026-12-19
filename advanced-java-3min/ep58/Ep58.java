public class Ep58 {
    // Open hierarchy: any library or teammate can add a subtype later.
    interface OpenShape { }
    record OpenCircle(double r) implements OpenShape { }
    record OpenSquare(double s) implements OpenShape { }
    record OpenTriangle(double b, double h) implements OpenShape { }

    // Closed hierarchy: the compiler knows every subtype that can exist.
    sealed interface Shape permits Circle, Square { }
    record Circle(double r) implements Shape { }
    record Square(double s) implements Shape { }

    static int silentDefaults = 0;

    static double openArea(OpenShape s) {
        if (s instanceof OpenCircle c) return Math.PI * c.r() * c.r();
        if (s instanceof OpenSquare q) return q.s() * q.s();
        silentDefaults++;                 // new subtype lands here, silently
        return 0.0;
    }

    static double area(Shape s) {
        return switch (s) {               // no default: exhaustive by sealing
            case Circle c -> Math.PI * c.r() * c.r();
            case Square q -> q.s() * q.s();
        };
    }

    public static void main(String[] args) {
        double open = openArea(new OpenCircle(1))
                    + openArea(new OpenSquare(2))
                    + openArea(new OpenTriangle(2, 1));
        double sealed = area(new Circle(1)) + area(new Square(2));

        System.out.printf("open hierarchy:   total %.3f, silent defaults %d%n",
                          open, silentDefaults);
        System.out.printf("sealed hierarchy: total %.3f, silent defaults 0%n", sealed);
        System.out.println("isSealed=" + Shape.class.isSealed()
                + ", permitted=" + Shape.class.getPermittedSubclasses().length);
    }
}
