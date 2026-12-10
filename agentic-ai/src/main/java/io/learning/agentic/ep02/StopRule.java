package io.learning.agentic.ep02;

import java.util.Set;

/**
 * The stop test. It runs in your code, on every turn, and every branch returns a
 * reason you can log. A boolean would hide whether the run ended well.
 */
public final class StopRule {

    private final int maxSteps;
    private final Set<String> seen = new java.util.HashSet<>();

    public StopRule(int maxSteps) {
        if (maxSteps < 1) {
            throw new IllegalArgumentException("maxSteps must be at least 1");
        }
        this.maxSteps = maxSteps;
    }

    /**
     * @param step           turn number, counting from zero
     * @param finalAnswer    the answer the model claims, or null if it called a tool
     * @param fingerprint    tool name plus normalised arguments, or null for no call
     * @param stateChanged   whether the last call changed anything outside the conversation
     */
    public Stop decide(int step, String finalAnswer, String fingerprint, boolean stateChanged) {
        if (finalAnswer != null) {
            return new Stop.Final(finalAnswer);
        }
        if (step + 1 >= maxSteps) {
            return new Stop.Budget(step + 1);
        }
        if (fingerprint != null && !stateChanged) {
            if (!seen.add(fingerprint)) {
                return new Stop.NoProgress(fingerprint);
            }
        } else if (fingerprint != null) {
            seen.add(fingerprint);
        }
        return null;
    }

    public int maxSteps() {
        return maxSteps;
    }
}
