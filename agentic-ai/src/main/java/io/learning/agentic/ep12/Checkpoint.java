package io.learning.agentic.ep12;

import java.util.List;

/** What a crash must not lose: where the run was, and what it already did. */
public record Checkpoint(String runId, int step, List<String> completed, String pendingKey) {

    public Checkpoint {
        completed = List.copyOf(completed);
    }
}
