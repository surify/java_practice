package functional;

import java.util.*;

public class ModernJava {
    public static void main(String[] args) {
        records();
        sealedTypes();
        patternMatching();
        textBlocks();
        puttingItTogether();
    }

    record Point(int x, int y) {
        static Point origin() { return new Point(0, 0); }
        double distanceTo(Point other) { return Math.hypot(x - other.x, y - other.y); }
    }

    record Range(int lo, int hi) {
        Range {
            if (lo > hi) throw new IllegalArgumentException("lo > hi: " + lo + " > " + hi);
        }
    }

    record Email(String value) {
        Email {
            value = value.trim().toLowerCase();
            if (!value.contains("@")) throw new IllegalArgumentException("invalid email: " + value);
        }
    }

    record Pair<A, B>(A first, B second) {}

    interface Named { String name(); }
    record Person(String name, int age) implements Named {}

    static void records() {
        header("1. RECORDS");

        var p1 = new Point(3, 4);
        var p2 = new Point(3, 4);
        show("toString()", p1);
        show("accessor p1.x()", p1.x());
        show("p1.equals(p2)  (value equality)", p1.equals(p2));
        show("p1 == p2       (reference)", p1 == p2);
        show("same hashCode", p1.hashCode() == p2.hashCode());
        show("distance to origin", p1.distanceTo(Point.origin()));

        try {
            new Range(5, 1);
        } catch (IllegalArgumentException ex) {
            show("compact ctor validation", ex.getMessage());
        }
        show("compact ctor normalising", new Email("  Asha@Example.COM "));

        show("generic record", new Pair<>("age", 34));
        Named named = new Person("Asha", 34);
        show("via interface", named.name());

        Map<Point, String> grid = new HashMap<>();
        grid.put(new Point(1, 2), "treasure");
        show("lookup with an equal key", grid.get(new Point(1, 2)));

        var moved = new Point(p1.x() + 1, p1.y());
        show("copy with a change", moved);

        record NameLen(String name, int len) {}
        List<NameLen> lens = new ArrayList<>();
        for (String w : List.of("kiwi", "fig", "banana")) lens.add(new NameLen(w, w.length()));
        lens.sort(Comparator.comparingInt(NameLen::len));
        show("local record", lens);
    }

    sealed interface Shape permits Circle, Rectangle, Triangle {}
    record Circle(double radius) implements Shape {}
    record Rectangle(double width, double height) implements Shape {}
    record Triangle(double base, double height) implements Shape {}

    static abstract sealed class Vehicle permits Car, Truck {}
    static final class Car extends Vehicle {}
    static non-sealed class Truck extends Vehicle {}
    static class PickupTruck extends Truck {}

    static String wheels(Vehicle v) {
        return switch (v) {
            case Car c   -> "car: 4 wheels";
            case Truck t -> "truck: 6+ wheels";
        };
    }

    static void sealedTypes() {
        header("2. SEALED TYPES");

        Shape[] shapes = { new Circle(1), new Rectangle(2, 3), new Triangle(4, 5) };
        for (Shape s : shapes) {
            show("area of " + s, String.format("%.2f", area(s)));
        }
        show("wheels(new Car())", wheels(new Car()));
        show("wheels(new PickupTruck())", wheels(new PickupTruck()));
    }

    record Line(Point from, Point to) {}

    static double area(Shape s) {
        return switch (s) {
            case Circle c    -> Math.PI * c.radius() * c.radius();
            case Rectangle r -> r.width() * r.height();
            case Triangle t  -> 0.5 * t.base() * t.height();
        };
    }

    static String classify(Shape s) {
        return switch (s) {
            case Circle c when c.radius() > 10      -> "large circle";
            case Circle c                           -> "circle";
            case Rectangle(double w, double h) when w == h -> "square";
            case Rectangle r                        -> "rectangle";
            case Triangle t                         -> "triangle";
        };
    }

    static String describe(Object o) {
        return switch (o) {
            case null                 -> "null!";
            case Integer i when i > 100 -> "big int " + i;
            case Integer i            -> "int " + i;
            case String s             -> "string of length " + s.length();
            case int[] arr            -> "int array of " + arr.length;
            default                   -> "other: " + o.getClass().getSimpleName();
        };
    }

    static String describeLine(Object o) {
        if (o instanceof Line(Point(var x1, var y1), Point(var x2, var y2))) {
            return "line from (" + x1 + "," + y1 + ") to (" + x2 + "," + y2 + ")";
        }
        return "not a line";
    }

    static void patternMatching() {
        header("3. PATTERN MATCHING");

        Object o = "hello world";

        if (o instanceof String s && s.length() > 5) {
            show("instanceof pattern", s.toUpperCase());
        }

        show("describe(42)", describe(42));
        show("describe(500)", describe(500));
        show("describe(\"text\")", describe("text"));
        show("describe(int[3])", describe(new int[]{1, 2, 3}));
        show("describe(3.14)", describe(3.14));
        show("describe(null)", describe(null));

        show("classify(Circle 12)", classify(new Circle(12)));
        show("classify(Circle 2)", classify(new Circle(2)));
        show("classify(Rectangle 2x2)", classify(new Rectangle(2, 2)));
        show("classify(Rectangle 2x3)", classify(new Rectangle(2, 3)));
        show("classify(Triangle)", classify(new Triangle(3, 4)));

        show("describeLine(Line)", describeLine(new Line(new Point(0, 0), new Point(3, 4))));
        show("describeLine(String)", describeLine("nope"));
    }

    static void textBlocks() {
        header("4. TEXT BLOCKS");

        String json = """
            {
              "name": "Asha",
              "skills": ["Java", "React"]
            }
            """;
        showBlock("JSON", json);

        String indentDemo = """
              two extra spaces here
            base indentation is set by the least-indented line
            """;
        showBlock("incidental whitespace stripped", indentDemo);

        String keepIndent = """
            keep 4 leading spaces
        """;
        showBlock("closing delimiter moved left", keepIndent);

        String oneLine = """
            Java text blocks keep line breaks, \
            unless a line ends with a backslash.""";
        showBlock("line continuation", oneLine);

        String padded = """
            ab\s\s
            cd\s\s
            """;
        show("\\s keeps trailing spaces", padded.replace(" ", "_").replace("\n", "|"));

        String sql = """
            SELECT id, name
            FROM employees
            WHERE dept = '%s' AND age > %d
            ORDER BY name
            """.formatted("Eng", 30);
        showBlock("SQL via formatted()", sql);
    }

    sealed interface Expr permits Num, Add, Mul, Neg {}
    record Num(double value) implements Expr {}
    record Add(Expr left, Expr right) implements Expr {}
    record Mul(Expr left, Expr right) implements Expr {}
    record Neg(Expr operand) implements Expr {}

    static double eval(Expr e) {
        return switch (e) {
            case Num(double v)       -> v;
            case Add(Expr l, Expr r) -> eval(l) + eval(r);
            case Mul(Expr l, Expr r) -> eval(l) * eval(r);
            case Neg(Expr operand)   -> -eval(operand);
        };
    }

    static String render(Expr e) {
        return switch (e) {
            case Num(var v)          -> String.valueOf(v);
            case Add(var l, var r)   -> "(" + render(l) + " + " + render(r) + ")";
            case Mul(var l, var r)   -> "(" + render(l) + " * " + render(r) + ")";
            case Neg(var operand)    -> "-" + render(operand);
        };
    }

    static void puttingItTogether() {
        header("5. PUTTING IT TOGETHER");
        Expr expr = new Mul(new Add(new Num(2), new Num(3)), new Neg(new Num(4)));
        show("render", render(expr));
        show("eval", eval(expr));
    }

    static void header(String title) {
        System.out.println("\n=== " + title + " ===");
    }

    static void show(String label, Object value) {
        System.out.printf("%-36s -> %s%n", label, value);
    }

    static void showBlock(String label, String text) {
        System.out.println(label + ":");
        text.lines().forEach(line -> System.out.println("   | " + line));
    }
}
