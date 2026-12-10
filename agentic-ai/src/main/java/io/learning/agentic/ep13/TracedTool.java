package io.learning.agentic.ep13;

import io.learning.agentic.ep06.Tool;

/**
 * Wraps a tool so every call produces a span carrying the tool name, the step
 * number and the outcome. Instrument once, in the wrapper, not in every tool.
 */
public final class TracedTool implements Tool.Reader {

    private final Tool.Reader delegate;
    private final Tracer tracer;

    public TracedTool(Tool.Reader delegate, Tracer tracer) {
        this.delegate = delegate;
        this.tracer = tracer;
    }

    @Override
    public String name() {
        return delegate.name();
    }

    @Override
    public String run(String input) {
        Span span = Span.open("tool." + name()).with("step", "1");
        try {
            String out = delegate.run(input);
            tracer.record(span.with("outcome", "ok").with("size", String.valueOf(out.length())).close());
            return out;
        } catch (RuntimeException failure) {
            tracer.record(span.with("outcome", "error").with("error", failure.getClass().getSimpleName()).close());
            throw failure;
        }
    }
}
