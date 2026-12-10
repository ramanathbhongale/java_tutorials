package io.learning.agentic.ep04;

/** Durable run state. In a real system this is a row, not a field. */
public interface RunStore {

    void save(RunState state);

    RunState load(String runId);

    /** A store with no persistence, useful only in tests. */
    static RunStore inMemory() {
        var map = new java.util.HashMap<String, RunState>();
        return new RunStore() {
            @Override
            public void save(RunState state) {
                map.put(state.runId(), state);
            }

            @Override
            public RunState load(String runId) {
                RunState found = map.get(runId);
                if (found == null) {
                    throw new IllegalStateException("no run " + runId);
                }
                return found;
            }
        };
    }
}
