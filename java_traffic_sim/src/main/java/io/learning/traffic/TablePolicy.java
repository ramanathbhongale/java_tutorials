package io.learning.traffic;

import java.util.HashMap;
import java.util.Map;

/**
 * A policy that owns a table instead of a formula.
 *
 * The state is the phase plus a bucket of the queue that is waiting for it, so
 * a table can hold a different green time for a quiet phase and a busy one. The
 * table is filled by {@link Trainer}; the fallback is what happens when a state
 * was never seen during training, which is the interesting case.
 */
public final class TablePolicy implements Policy {

    /** Bucket edges on the number of vehicles waiting for this phase. */
    private static final int[] EDGES = {0, 1, 3, 6, 12, 24};

    public record Key(Phase phase, int bucket) {
    }

    private final Map<Key, Double> table;
    private final double fallback;
    private final Map<Key, Long> visits = new HashMap<>();
    private long hits;
    private long misses;

    public TablePolicy(Map<Key, Double> table, double fallback) {
        this.table = new HashMap<>(table);
        this.fallback = fallback;
    }

    public static int bucket(int waitingHere) {
        int bucket = 0;
        while (bucket < EDGES.length - 1 && waitingHere >= EDGES[bucket + 1]) {
            bucket++;
        }
        return bucket;
    }

    public static int buckets() {
        return EDGES.length;
    }

    @Override
    public double greenFor(Reading reading) {
        Key key = new Key(reading.phase(), bucket(reading.waitingHere()));
        Double learned = table.get(key);
        if (learned == null) {
            misses++;
            return fallback;
        }
        hits++;
        visits.merge(key, 1L, Long::sum);
        return learned;
    }

    @Override
    public String name() {
        return "learned";
    }

    public Map<Key, Double> table() {
        return table;
    }

    public double fallback() {
        return fallback;
    }

    /** Decisions served from the table since the last reset. */
    public long hits() {
        return hits;
    }

    /** Decisions that fell back because the state was never trained. */
    public long misses() {
        return misses;
    }

    public double unseenShare() {
        long total = hits + misses;
        return total == 0 ? 0 : (double) misses / total;
    }

    public void resetCounters() {
        hits = 0;
        misses = 0;
    }

    /** How often each state was actually used, so training can drop the rest. */
    public Map<Key, Long> visits() {
        return visits;
    }
}
