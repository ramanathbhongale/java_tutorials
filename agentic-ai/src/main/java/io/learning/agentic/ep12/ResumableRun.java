package io.learning.agentic.ep12;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * A run that survives a restart. The checkpoint is written before the side
 * effect, so a crash leaves a visible pending step instead of a silent double.
 */
public final class ResumableRun {

    private final CheckpointStore store;
    private final List<String> steps;
    private final Consumer<String> sideEffect;

    public ResumableRun(CheckpointStore store, List<String> steps, Consumer<String> sideEffect) {
        this.store = store;
        this.steps = List.copyOf(steps);
        this.sideEffect = sideEffect;
    }

    public Checkpoint run(String runId) {
        var done = new ArrayList<String>();
        for (int i = 0; i < steps.size(); i++) {
            String step = steps.get(i);
            store.save(new Checkpoint(runId, i, done, step));   // before the effect
            sideEffect.accept(step);
            done.add(step);
            store.save(new Checkpoint(runId, i + 1, done, null));
        }
        return new Checkpoint(runId, steps.size(), done, null);
    }

    public Checkpoint resume(String runId) {
        Checkpoint last = store.latest(runId);
        if (last.pendingKey() != null) {
            throw new IllegalStateException(
                    "step " + last.pendingKey() + " has an unknown outcome; reconcile before resume");
        }
        return run(runId);
    }
}
