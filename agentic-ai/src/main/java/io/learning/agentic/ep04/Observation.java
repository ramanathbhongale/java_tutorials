package io.learning.agentic.ep04;

/** One recorded fact. The transcript is built from these, not stored as prose. */
public record Observation(int step, String tool, String result, long atEpochMillis) {}
