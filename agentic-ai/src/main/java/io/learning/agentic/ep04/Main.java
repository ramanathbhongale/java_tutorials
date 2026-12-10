package io.learning.agentic.ep04;

import java.util.List;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep04.Main */
public final class Main {

    public static void main(String[] args) {
        resumesFromTheLastStep();
        pendingCallSurvivesACrash();
        System.out.println("ep04 self-check passed");
    }

    private static void resumesFromTheLastStep() {
        var store = RunStore.inMemory();
        var state = new RunState("run-1", 0, List.of(), null, "fp0");
        store.save(state);

        state = state.next(1, new Observation(1, "search", "3 rows", 0L), null);
        store.save(state);

        var resumed = store.load("run-1");
        assert resumed.step() == 1 : "must resume at the persisted step";
        assert resumed.observations().size() == 1 : resumed.observations();
    }

    private static void pendingCallSurvivesACrash() {
        var store = RunStore.inMemory();
        var pending = new PendingCall("refund", "order-9", "key-9");
        store.save(new RunState("run-2", 3, List.of(), pending, "fp3"));

        var resumed = store.load("run-2");
        assert resumed.pending() != null : "a crash mid-call must leave the call visible";
        assert resumed.pending().idempotencyKey().equals("key-9");
    }

    private Main() {
    }
}
