package io.learning.traffic;

/**
 * Demand split that counts walkers as traffic.
 *
 * One walker costs about 1.5 vehicle slots of green: a walker leaves the kerb
 * every 1.2 s, a through vehicle every 1.8 s, so the ratio is 1.8 / 1.2. The
 * weight is a parameter, not a constant, because the headways are a property of
 * the junction and a real controller is tuned on site.
 *
 * Everything else is the adaptive formula: share the pool by demand, clamp it
 * so no phase is skipped and none hogs the junction.
 */
public record FairPolicy(double totalGreen, double minGreen, double maxGreen,
                         double walkerWeight) implements Policy {

    /**
     * A walker leaves the kerb every 1.2 s, a through vehicle every 1.8 s, so
     * the headway ratio is 1.5 vehicle slots per walker. Measured, 1.0 keeps
     * the vehicle tail at the adaptive level and still cuts the walker wait
     * five times, so 1.0 is what ships; the ratio is where the number starts,
     * not where it ends.
     */
    public static final double WALKER_WEIGHT = 1.0;

    public FairPolicy() {
        this(26, 4, 18, WALKER_WEIGHT);
    }

    @Override
    public String name() {
        return "fair";
    }

    @Override
    public double greenFor(Reading reading) {
        boolean walking = reading.phase() == Phase.SCATTER;
        double walkerDemand = reading.walkersWaiting() * walkerWeight;
        double here = walking ? walkerDemand : reading.waitingHere();
        double total = reading.waitingTotal() + walkerDemand;
        if (total <= 0) {
            return minGreen;
        }
        double share = totalGreen * here / total;
        return Math.max(minGreen, Math.min(maxGreen, share));
    }
}
