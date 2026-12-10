package io.learning.agentic.ep04;

import java.util.List;

/**
 * Everything needed to resume a run after a crash. Persisted before the side
 * effect, never after, so an unknown outcome is detectable rather than silent.
 */
public record RunState(
        String runId,
        int step,
        List<Observation> observations,
        PendingCall pending,
        String fingerprint) {

    public RunState {
        observations = List.copyOf(observations);
    }

    public RunState next(int newStep, Observation observation, PendingCall next) {
        var all = new java.util.ArrayList<>(observations);
        all.add(observation);
        return new RunState(runId, newStep, all, next, fingerprint);
    }
}
