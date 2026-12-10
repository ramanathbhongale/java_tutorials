package io.learning.agentic.ep12;

/** Durable checkpoint storage. A row with a unique run id is enough. */
public interface CheckpointStore {

    void save(Checkpoint checkpoint);

    Checkpoint latest(String runId);
}
