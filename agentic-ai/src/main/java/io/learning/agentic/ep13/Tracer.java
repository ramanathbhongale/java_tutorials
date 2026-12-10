package io.learning.agentic.ep13;

import java.util.List;

/** Collects spans. In production this is OpenTelemetry, with the same shape. */
public interface Tracer {

    void record(Span span);

    List<Span> spans();
}
