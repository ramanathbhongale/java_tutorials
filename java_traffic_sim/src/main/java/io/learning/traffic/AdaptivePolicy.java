package io.learning.traffic;

/**
 * Splits a fixed pool of green time by demand: a phase that holds a large
 * share of the waiting traffic gets a large share of the time. Bounded, so no
 * phase is skipped and none hogs the junction.
 *
 * A real actuated controller extends the green while detectors keep seeing
 * cars. This one reads the queue once, at phase start, which is enough to show
 * the trade-off without a detector model.
 */
public record AdaptivePolicy(double totalGreen, double minGreen, double maxGreen)
        implements Policy {

    public AdaptivePolicy() {
        this(26, 4, 18);
    }

    @Override
    public String name() {
        return "adaptive";
    }

    @Override
    public double greenFor(Phase phase, int waitingHere, int waitingTotal) {
        if (phase == Phase.SCATTER) {
            return FixedPolicy.SCATTER_GREEN;
        }
        int total = Math.max(waitingTotal, 1);
        double share = totalGreen * (double) waitingHere / total;
        return Math.max(minGreen, Math.min(maxGreen, share));
    }
}
