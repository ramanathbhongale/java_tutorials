package io.learning.jvmai.ep01;

import java.time.Duration;

/**
 * Total time one user request may spend, retries included.
 *
 * <p>This is the number that keeps a retry loop from outliving the caller's own
 * deadline. Episode 1: the read timeout bounds one attempt, the budget bounds
 * all attempts.
 */
public final class Budget {

    private final Duration total;
    private Duration left;

    public Budget(Duration total) {
        if (total.isNegative() || total.isZero()) {
            throw new IllegalArgumentException("budget must be positive: " + total);
        }
        this.total = total;
        this.left = total;
    }

    public static Budget of(Duration total) {
        return new Budget(total);
    }

    /** True when a whole further attempt still fits in what is left. */
    public boolean canRetry(Duration attempt) {
        return attempt.compareTo(left) < 0;
    }

    public void spend(Duration used) {
        left = left.minus(used);
    }

    public Duration total() {
        return total;
    }

    public Duration left() {
        return left;
    }
}
