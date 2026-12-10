package io.learning.agentic.ep02;

/** Every run ends with one of these. Unknown is not a case, on purpose. */
public sealed interface Stop permits Stop.Final, Stop.Budget, Stop.NoProgress, Stop.Verified {

    record Final(String answer) implements Stop {}

    record Budget(int steps) implements Stop {}

    record NoProgress(String fingerprint) implements Stop {}

    record Verified(String evidence) implements Stop {}
}
