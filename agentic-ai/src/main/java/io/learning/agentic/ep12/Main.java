package io.learning.agentic.ep12;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep12.Main */
public final class Main {

    public static void main(String[] args) {
        checkpointWrittenBeforeTheEffect();
        unknownOutcomeIsRefusedNotRepeated();
        System.out.println("ep12 self-check passed");
    }

    private static void checkpointWrittenBeforeTheEffect() {
        var store = new Store();
        var effects = new ArrayList<String>();
        var run = new ResumableRun(store, List.of("charge", "notify"), effects::add);

        var done = run.run("r1");
        assert done.completed().equals(List.of("charge", "notify")) : done;
        assert effects.equals(List.of("charge", "notify")) : effects;
        assert store.latest("r1").pendingKey() == null : "no step may be left pending";
    }

    private static void unknownOutcomeIsRefusedNotRepeated() {
        var store = new Store();
        var effects = new ArrayList<String>();
        store.save(new Checkpoint("r2", 1, List.of("charge"), "notify"));
        var run = new ResumableRun(store, List.of("charge", "notify"), effects::add);

        try {
            run.resume("r2");
            throw new AssertionError("a pending step must stop the resume");
        } catch (IllegalStateException expected) {
            assert expected.getMessage().contains("unknown outcome");
            assert effects.isEmpty() : "nothing may run before reconciliation";
        }
    }

    private static final class Store implements CheckpointStore {
        private final HashMap<String, Checkpoint> map = new HashMap<>();

        @Override
        public void save(Checkpoint checkpoint) {
            map.put(checkpoint.runId(), checkpoint);
        }

        @Override
        public Checkpoint latest(String runId) {
            return map.get(runId);
        }
    }

    private Main() {
    }
}
