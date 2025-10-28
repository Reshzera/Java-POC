package org.example;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.OptionalDouble;

public class Main {
    public static void main(String[] args) {
        System.out.println("== Creation ==");
        Optional<String> a = Optional.of("Alice");
        Optional<String> b = Optional.ofNullable(null);
        Optional<String> c = Optional.empty();
        System.out.println(a);
        System.out.println(b);
        System.out.println(c);

        System.out.println("\n== Presence ==");
        System.out.println(a.isPresent());
        System.out.println(b.isEmpty());
        a.ifPresent(v -> System.out.println("present:" + v));
        b.ifPresentOrElse(v -> System.out.println("present:" + v), () -> System.out.println("absent"));

        System.out.println("\n== Retrieval ==");
        String r1 = b.orElse("fallback");
        String r2 = b.orElseGet(() -> {
            System.out.println("compute on demand");
            return "lazy";
        });
        try {
            String r3 = b.orElseThrow(() -> new NoSuchElementException("missing"));
            System.out.println(r3);
        } catch (NoSuchElementException ex) {
            System.out.println(ex.getMessage());
        }
        String r4 = b.or(() -> Optional.of("alt")).get();
        System.out.println(r1 + "|" + r2 + "|" + r4);

        System.out.println("\n== Map / FlatMap / Filter ==");
        String r5 = Optional.of("  java  ").map(String::trim).map(String::toUpperCase).orElse("none");
        System.out.println(r5);
        Optional<String> r6 = Optional.of("bob").flatMap(s -> s.length() <= 3 ? Optional.of(s.toUpperCase()) : Optional.empty());
        System.out.println(r6.orElse("empty"));
        String r7 = Optional.of("abc123").filter(s -> s.matches(".*\\d+")).orElse("no digits");
        System.out.println(r7);

        System.out.println("\n== Chaining nested optionals ==");
        Optional<String> city = Optional.of("NYC");
        Optional<String> street = Optional.of("5th Ave");
        Optional<Optional<String>> nested = Optional.of(city);
        String r8 = nested.flatMap(x -> x).orElse("no city");
        System.out.println(r8);
        String r9 = Optional.of(street).flatMap(x -> x).map(s -> s + ", " + r8).orElse("incomplete");
        System.out.println(r9);

        System.out.println("\n== With collections and maps ==");
        Map<String, Integer> counts = new HashMap<>();
        counts.put("errors", 1);
        counts.put("warnings", null);
        int r10 = Optional.ofNullable(counts.get("errors")).orElse(0);
        int r11 = Optional.ofNullable(counts.get("warnings")).orElseGet(() -> 0);
        int r12 = Optional.ofNullable(counts.get("missing")).or(() -> Optional.of(42)).get();
        System.out.println(r10 + "|" + r11 + "|" + r12);

        System.out.println("\n== Stream interop ==");
        List<Optional<Integer>> ops = List.of(Optional.of(1), Optional.empty(), Optional.of(3));
        List<Integer> present = ops.stream().flatMap(Optional::stream).toList();
        System.out.println(present);
        long cnt = Stream.ofNullable((String) null).count();
        System.out.println(cnt);
        Optional<Integer> firstEven = Stream.of(1, 5, 8, 11).filter(n -> n % 2 == 0).findFirst();
        System.out.println(firstEven.orElse(-1));

        System.out.println("\n== Optional primitives ==");
        OptionalInt oi = IntStream.of(2, 7, 1, 9).max();
        oi.ifPresentOrElse(v -> System.out.println("max:" + v), () -> System.out.println("empty"));
        OptionalLong ol = OptionalLong.empty();
        System.out.println(ol.isEmpty());
        OptionalDouble od = IntStream.range(0, 0).average();
        System.out.println(od.isEmpty());

        System.out.println("\n== Business-like snippets ==");
        BigDecimal credit = ThreadLocalRandom.current().nextBoolean() ? new BigDecimal("500") : null;
        BigDecimal doubled = Optional.ofNullable(credit)
                .filter(v -> v.compareTo(BigDecimal.ZERO) > 0)
                .map(v -> v.multiply(BigDecimal.valueOf(2)))
                .orElse(BigDecimal.ZERO);
        System.out.println(doubled);

        String email = "user@example.com";
        String domain = Optional.ofNullable(email)
                .filter(e -> e.contains("@"))
                .map(e -> e.substring(e.indexOf('@') + 1))
                .filter(d -> d.contains("."))
                .orElse("invalid");
        System.out.println(domain);

        LocalDate expiry = ThreadLocalRandom.current().nextBoolean() ? LocalDate.now().minusDays(1) : LocalDate.now().plusDays(2);
        String tokenStatus = Optional.ofNullable(expiry)
                .map(d -> d.isBefore(LocalDate.now()) ? "expired" : "valid")
                .orElse("unknown");
        System.out.println(tokenStatus);

        System.out.println("\n== Fallback chains ==");
        Optional<String> env = Optional.ofNullable(System.getenv("APP_REGION"));
        Optional<String> props = Optional.of("eu-central-1");
        String region = env.or(() -> props).or(() -> Optional.of("us-east-1")).get();
        System.out.println(region);

        System.out.println("\n== Eager vs lazy difference ==");
        String eager = Optional.<String>empty().orElse(sideEffect("eager"));
        String lazy = Optional.<String>empty().orElseGet(() -> sideEffect("lazy"));
        System.out.println(eager + "|" + lazy);

        System.out.println("\n== Last element example with Optional ==");
        List<String> names = List.of("Ann", "Bea", "Cory");
        String last = Optional.of(names).filter(l -> !l.isEmpty()).map(l -> l.get(l.size() - 1)).orElse("none");
        System.out.println(last);
    }

    private static String sideEffect(String label) {
        System.out.println("compute:" + label);
        return label.toUpperCase();
    }
}
