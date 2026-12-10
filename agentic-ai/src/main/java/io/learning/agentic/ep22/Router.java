package io.learning.agentic.ep22;

/**
 * Route by task difficulty. A small model with a good tool contract beats a
 * large model with a bad one, and the difference is billed per run.
 */
public final class Router {

    public enum Tier {
        SMALL, MID, LARGE
    }

    public record Task(String name, boolean needsReasoning, int toolCount, boolean writes) {
    }

    public Tier choose(Task task) {
        if (task.writes()) {
            return Tier.LARGE;
        }
        if (task.needsReasoning() || task.toolCount() > 8) {
            return Tier.MID;
        }
        return Tier.SMALL;
    }

    /** Rough relative cost per thousand calls, for the arithmetic, not the invoice. */
    public long relativeCost(Task task, int calls) {
        long perCall = switch (choose(task)) {
            case SMALL -> 1;
            case MID -> 8;
            case LARGE -> 40;
        };
        if (calls < 0) {
            throw new IllegalArgumentException("calls must not be negative");
        }
        return perCall * calls;
    }
}
