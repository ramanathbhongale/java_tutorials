package io.learning.agentic.ep03;

/** A step budget, carried as a value so it can be logged with the run. */
public record Budget(int steps) {

    public Budget {
        if (steps < 1) {
            throw new IllegalArgumentException("steps must be at least 1");
        }
    }

    public static Budget ofSteps(int steps) {
        return new Budget(steps);
    }
}
