package io.learning.agentic.ep06;

import java.util.List;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep06.Main */
public final class Main {

    public static void main(String[] args) {
        registrySeparatesReadersFromWriters();
        unknownWriterFailsClosed();
        System.out.println("ep06 self-check passed");
    }

    private static void registrySeparatesReadersFromWriters() {
        var reads = new Tool.Reader() {
            @Override
            public String name() {
                return "search";
            }

            @Override
            public String run(String input) {
                return "2 hits";
            }
        };
        var writes = new Tool.Writer() {
            @Override
            public String name() {
                return "refund";
            }

            @Override
            public String run(String input) {
                return "refunded " + input;
            }
        };
        var registry = new Registry(List.of(reads, writes));

        assert registry.readers().size() == 1 : "one reader";
        assert registry.writers().size() == 1 : "one writer, never forked";
        assert registry.schema().equals(List.of("refund", "search")) : registry.schema();
        assert registry.readers().get(0).run("x").equals("2 hits") : "readers are free to call";
    }

    private static void unknownWriterFailsClosed() {
        var registry = new Registry(List.of());
        try {
            registry.writer("deleteEverything");
            throw new AssertionError("an unknown writer must fail, not fall through");
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("deleteEverything");
        }
    }

    private Main() {
    }
}
