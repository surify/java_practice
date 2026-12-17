package functional;

import java.util.*;
import java.util.function.*;
import java.util.stream.*;

public class FunctionalJava {
    record Employee(String name, String dept, double salary, int age) {}

    static final List<Employee> STAFF = List.of(
            new Employee("Asha",   "Eng",   120_000, 34),
            new Employee("Bala",   "Eng",    95_000, 28),
            new Employee("Chitra", "Sales",  70_000, 41),
            new Employee("Dev",    "Sales",  82_000, 37),
            new Employee("Esha",   "HR",     64_000, 30),
            new Employee("Farid",  "Eng",   150_000, 45));

    public static void main(String[] args) {
        lambdasAndFunctionalInterfaces();
        streams();
        optional();
    }

    @FunctionalInterface
    interface TriFunction<A, B, C, R> {
        R apply(A a, B b, C c);
    }

    static void lambdasAndFunctionalInterfaces() {
        header("1. LAMBDAS & FUNCTIONAL INTERFACES");

        Runnable anonymousClass = new Runnable() {
            @Override public void run() { System.out.println("old way: anonymous class"); }
        };
        Runnable lambda = () -> System.out.println("new way: lambda");
        anonymousClass.run();
        lambda.run();

        Comparator<String> byLength = (a, b) -> Integer.compare(a.length(), b.length());
        List<String> words = new ArrayList<>(List.of("banana", "fig", "apple", "kiwi"));
        words.sort(byLength);
        show("sorted by length", words);

        Function<String, Integer>          length  = s -> s.length();
        Predicate<String>                  isLong  = s -> s.length() > 4;
        Consumer<String>                   shout   = s -> System.out.println(s.toUpperCase() + "!");
        Supplier<String>                   greeting = () -> "hello";
        BiFunction<Integer, Integer, Integer> add  = (a, b) -> a + b;
        UnaryOperator<String>              trim    = s -> s.trim();
        BinaryOperator<Integer>            product = (a, b) -> a * b;

        show("Function.apply",       length.apply("lambda"));
        show("Predicate.test",       isLong.test("lambda"));
        shout.accept("consumer");
        show("Supplier.get",         greeting.get());
        show("BiFunction.apply",     add.apply(2, 3));
        show("UnaryOperator.apply",  trim.apply("  hi  "));
        show("BinaryOperator.apply", product.apply(4, 5));

        Function<Integer, Integer> doubleIt = x -> x * 2;
        Function<Integer, Integer> plusTen  = x -> x + 10;
        show("doubleIt.andThen(plusTen)(5)", doubleIt.andThen(plusTen).apply(5));
        show("doubleIt.compose(plusTen)(5)", doubleIt.compose(plusTen).apply(5));

        Predicate<Integer> even     = n -> n % 2 == 0;
        Predicate<Integer> positive = n -> n > 0;
        show("even.and(positive)(4)",  even.and(positive).test(4));
        show("even.negate()(4)",       even.negate().test(4));
        show("even.or(positive)(3)",   even.or(positive).test(3));

        TriFunction<Integer, Integer, Integer, Integer> volume = (l, w, h) -> l * w * h;
        show("TriFunction volume(2,3,4)", volume.apply(2, 3, 4));

        Function<String, Integer> parse   = Integer::parseInt;
        Consumer<Object>          print   = System.out::println;
        Function<String, String>  upper   = String::toUpperCase;
        Supplier<List<String>>    newList = ArrayList::new;

        show("static ref  Integer::parseInt", parse.apply("42") + 1);
        print.accept("bound ref  System.out::println");
        show("unbound ref String::toUpperCase", upper.apply("abc"));
        List<String> fresh = newList.get();
        fresh.add("x");
        show("constructor ref ArrayList::new", fresh);

        int base = 100;
        Function<Integer, Integer> addBase = x -> x + base;

        show("captured variable", addBase.apply(5));
    }

    static void streams() {
        header("2. STREAMS");

        List<String> topEarners = STAFF.stream()
                .filter(e -> e.salary() > 80_000)
                .sorted(Comparator.comparingDouble(Employee::salary).reversed())
                .map(Employee::name)
                .toList();
        show("earning > 80k, highest first", topEarners);

        double totalPayroll = STAFF.stream().mapToDouble(Employee::salary).sum();
        OptionalDouble avgAge = STAFF.stream().mapToInt(Employee::age).average();
        int sumOfAges = STAFF.stream().map(Employee::age).reduce(0, Integer::sum);
        Optional<Employee> oldest = STAFF.stream().max(Comparator.comparingInt(Employee::age));

        show("total payroll", totalPayroll);
        show("average age", String.format("%.1f", avgAge.orElse(0)));
        show("sum of ages via reduce", sumOfAges);
        show("oldest employee", oldest.map(Employee::name).orElse("n/a"));

        Map<String, List<String>> namesByDept = STAFF.stream().collect(
                Collectors.groupingBy(Employee::dept, TreeMap::new,
                        Collectors.mapping(Employee::name, Collectors.toList())));
        show("names by dept", namesByDept);

        Map<String, Double> payrollByDept = STAFF.stream().collect(
                Collectors.groupingBy(Employee::dept, TreeMap::new,
                        Collectors.summingDouble(Employee::salary)));
        show("payroll by dept", payrollByDept);

        Map<Boolean, Long> over40 = STAFF.stream().collect(
                Collectors.partitioningBy(e -> e.age() > 40, Collectors.counting()));
        show("count by age > 40", over40);

        String csv = STAFF.stream().map(Employee::name)
                .collect(Collectors.joining(", ", "[", "]"));
        show("joining", csv);

        List<List<Integer>> nested = List.of(List.of(1, 2), List.of(3), List.of(4, 5, 6));
        List<Integer> squares = nested.stream()
                .flatMap(List::stream)
                .map(n -> n * n)
                .toList();
        show("flatMap + map", squares);

        show("IntStream.rangeClosed(1,5).sum()", IntStream.rangeClosed(1, 5).sum());

        System.out.println("laziness demo (watch which elements are visited):");
        Optional<String> firstLong = Stream.of("a", "bb", "ccc", "dddd")
                .peek(s -> System.out.println("   visiting " + s))
                .filter(s -> s.length() > 1)
                .findFirst();
        show("first longer than 1 char", firstLong.orElseThrow());

        Stream<String> once = Stream.of("x", "y");
        once.count();
        try {
            once.count();
        } catch (IllegalStateException ex) {
            show("reusing a stream", ex.getMessage());
        }
    }

    record Address(String city) {}
    record User(String name, Address address) {}

    static final Map<String, User> USERS = Map.of(
            "u1", new User("Asha", new Address("Chennai")),
            "u2", new User("Bala", null));

    static Optional<User> findUser(String id) {
        return Optional.ofNullable(USERS.get(id));
    }

    static Optional<String> nickname(User u) {
        return u.name().equals("Asha") ? Optional.of("Ash") : Optional.empty();
    }

    static String expensiveDefault() {
        System.out.println("   (expensiveDefault() was called)");
        return "default";
    }

    static void optional() {
        header("3. OPTIONAL");

        Optional<String> present = Optional.of("value");
        Optional<String> empty   = Optional.empty();
        Optional<String> maybe   = Optional.ofNullable(null);
        show("present / empty / ofNullable(null)", present + " / " + empty + " / " + maybe);

        show("orElse", empty.orElse("fallback"));
        show("orElseGet", empty.orElseGet(() -> "computed fallback"));
        try {
            empty.orElseThrow(() -> new IllegalStateException("nothing here"));
        } catch (IllegalStateException ex) {
            show("orElseThrow", ex.getMessage());
        }
        present.ifPresent(v -> show("ifPresent", v));
        empty.ifPresentOrElse(v -> show("present", v), () -> show("ifPresentOrElse", "was empty"));

        System.out.println("orElse evaluates its argument EAGERLY:");
        present.orElse(expensiveDefault());
        System.out.println("orElseGet only calls the supplier when empty:");
        present.orElseGet(() -> expensiveDefault());

        for (String id : List.of("u1", "u2", "u3")) {
            String city = findUser(id)
                    .map(User::address)
                    .map(Address::city)
                    .orElse("unknown");
            show("city of " + id, city);
        }

        show("flatMap(nickname)", findUser("u1").flatMap(FunctionalJava::nickname));
        show("map(nickname) - the mistake", findUser("u1").map(FunctionalJava::nickname));

        show("filter", findUser("u1").filter(u -> u.name().startsWith("B")).isPresent());

        List<String> names = Stream.of("u1", "u9", "u2")
                .map(FunctionalJava::findUser)
                .flatMap(Optional::stream)
                .map(User::name)
                .toList();
        show("users found for u1,u9,u2", names);
    }

    static void header(String title) {
        System.out.println("\n=== " + title + " ===");
    }

    static void show(String label, Object value) {
        System.out.printf("%-36s -> %s%n", label, value);
    }
}
