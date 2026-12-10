package io.learning.agentic.ep13;

import java.util.Map;

/** One step, one span. Without these you cannot debug an agent, only guess. */
public record Span(String name, long startNanos, long endNanos, Map<String, String> attributes) {

    public static Span open(String name) {
        return new Span(name, System.nanoTime(), 0L, Map.of());
    }

    public Span with(String key, String value) {
        var next = new java.util.HashMap<>(attributes);
        next.put(key, value);
        return new Span(name, startNanos, endNanos, Map.copyOf(next));
    }

    public Span close() {
        return new Span(name, startNanos, System.nanoTime(), attributes);
    }

    public long millis() {
        return (endNanos - startNanos) / 1_000_000;
    }
}
