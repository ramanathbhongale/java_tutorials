package io.learning.agentic.ep14;

import java.util.List;

/** The tool calls a run made, in order. Prose is not the thing under test. */
public record Trajectory(List<String> calls) {

    public Trajectory {
        calls = List.copyOf(calls);
    }
}
