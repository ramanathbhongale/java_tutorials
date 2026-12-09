package io.learning.traffic;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Fills a {@link TablePolicy} by trying every candidate green time for every
 * state and keeping the one that scores best, averaged over a few demand
 * streams.
 *
 * This is policy iteration with a coarse action set and a short candidate list:
 * the simulator is free to reset, so planning beats trial-and-error learning.
 * The point of the exercise is not the optimiser, it is what the table does
 * when the demand changes.
 */
public final class Trainer {

    private static final double[] CANDIDATES = {5, 6, 8, 10, 14};
    /** A table that serves fewer vehicles than this share of fixed is rejected. */
    private static final double FLOOR = 0.98;

    private Trainer() {
    }

    /** Start each phase from the shipped fixed schedule, which is a sane prior. */
    static double startFor(Phase phase) {
        return FixedPolicy.isLeftPhase(phase) ? FixedPolicy.LEFT_GREEN
                : phase == Phase.SCATTER ? FixedPolicy.SCATTER_GREEN
                : FixedPolicy.THROUGH_GREEN;
    }

    /** Lower is better: vehicle wait plus half the walker wait, under a throughput floor. */
    public static double score(TablePolicy policy, long[] seeds, double demand,
                               double seconds, int floor, double pedWeight) {
        double total = 0;
        for (long seed : seeds) {
            Simulator sim = new Simulator(Clock.virtual(), seed, policy,
                    Set.of(), demand);
            sim.run(seconds);
            Metrics m = sim.metrics();
            total += m.averageVehicleWait()
                    + pedWeight * m.averagePedestrianWait();
            if (m.vehiclesServed() < floor) {
                total += 1000 * (1 - (double) m.vehiclesServed() / floor);
            }
        }
        return total / seeds.length;
    }

    public static TablePolicy train(long[] seeds, double demand, double seconds,
                                    double pedWeight) {
        int floor = Integer.MAX_VALUE;
        for (long seed : seeds) {
            Simulator baseline = new Simulator(Clock.virtual(), seed,
                    new FixedPolicy(), Set.of(), demand);
            baseline.run(seconds);
            floor = Math.min(floor,
                    (int) Math.floor(FLOOR * baseline.metrics().vehiclesServed()));
        }

        Map<TablePolicy.Key, Double> table = new HashMap<>();
        for (Phase phase : Phase.CYCLE) {
            for (int bucket = 0; bucket < TablePolicy.buckets(); bucket++) {
                table.put(new TablePolicy.Key(phase, bucket), startFor(phase));
            }
        }
        TablePolicy policy = new TablePolicy(table, startFor(Phase.NS_STRAIGHT));

        // Only keep the states the junction actually visits. A cell nobody has
        // seen is not a value, and pretending otherwise is how a table lies.
        for (long seed : seeds) {
            Simulator probe = new Simulator(Clock.virtual(), seed, policy,
                    Set.of(), demand);
            probe.run(seconds);
        }
        policy.table().keySet().removeIf(key -> policy.visits()
                .getOrDefault(key, 0L) < 2);
        policy.resetCounters();
        policy.visits().clear();

        double best = score(policy, seeds, demand, seconds, floor, pedWeight);

        boolean improved = true;
        int rounds = 0;
        while (improved && rounds < 6) {
            improved = false;
            rounds++;
            for (TablePolicy.Key key : List.copyOf(policy.table().keySet())) {
                double keep = policy.table().get(key);
                double bestValue = keep;
                double bestScore = best;
                for (double candidate : CANDIDATES) {
                    policy.table().put(key, candidate);
                    double score = score(policy, seeds, demand, seconds, floor,
                            pedWeight);
                    if (score < bestScore - 1e-9) {
                        bestScore = score;
                        bestValue = candidate;
                    }
                }
                policy.table().put(key, bestValue);
                if (bestValue != keep) {
                    best = bestScore;
                    improved = true;
                }
            }
        }
        policy.resetCounters();
        return policy;
    }
}
