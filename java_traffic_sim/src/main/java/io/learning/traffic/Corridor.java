package io.learning.traffic;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Three junctions in series along one arterial, each with its own controller
 * and its own local clock.
 *
 * Junction k starts its cycle at global time k * offset, so the offset is a
 * property of the corridor, not of a phase. Through traffic in one direction is
 * passed from stop line to stop line after a fixed travel time; everything else
 * leaves the system at the junction where it turns.
 *
 * A vehicle is a clean pass when it reaches the last stop line without waiting
 * more than a tick at any of the three. That is the platoon survival number.
 */
public final class Corridor {

    /** Seconds between stop lines: 400 m at 20 m/s. */
    public static final double TRAVEL = 20;

    /** Rolling up behind the car in front is not a stop; waiting a red is. */
    private static final double STOPPED = 2.0;

    private final List<Simulator> junctions = new ArrayList<>();
    private final double[] offsets = new double[3];
    private final Deque<Pending> pending = new ArrayDeque<>();
    private final Map<Long, Integer> stops = new HashMap<>();
    private final Map<Long, Boolean> cleanAfterFirst = new HashMap<>();
    private final Metrics arterial = new Metrics();
    private final double travel;
    private final double demand;
    private long complete;
    private long cleanPasses;
    private long cleanFirst;
    private long stopsTotal;
    private double now;

    private record Pending(double due, int target, long id, double localArrival) {
    }

    public Corridor(long seed, Policy policy, double offset) {
        this(seed, policy, offset, TRAVEL);
    }

    public Corridor(long seed, Policy policy, double offset, double travel) {
        this(seed, policy, offset, travel, 0.45);
    }

    public Corridor(long seed, Policy policy, double offset, double travel,
                    double demand) {
        this.travel = travel;
        this.demand = demand;
        for (int k = 0; k < 3; k++) {
            offsets[k] = k * offset;
            Set<Movement> suppressed = k == 0
                    ? Set.of()
                    : EnumSet.of(Movement.S_THROUGH);
            junctions.add(new Simulator(Clock.virtual(-offsets[k]), seed + k,
                    policy, suppressed, demand));
        }
    }

    public void step() {
        now += Simulator.TICK;
        for (int k = 0; k < junctions.size(); k++) {
            Simulator junction = junctions.get(k);
            junction.step();
            for (Simulator.OnRoad left : junction.departures()) {
                collect(k, left);
            }
            junction.departures().clear();
        }
        deliver();
    }

    private void collect(int k, Simulator.OnRoad left) {
        if (left.movement() != Movement.S_THROUGH) {
            return;
        }
        arterial.vehicleServed(left.waited());
        boolean waited = left.waited() > STOPPED;
        int stopped = stops.getOrDefault(left.id(), 0) + (waited ? 1 : 0);
        stops.put(left.id(), stopped);
        if (k == 0) {
            cleanFirst++;
        } else if (!waited) {
            cleanAfterFirst.put(left.id(), true);
        }
        if (k == junctions.size() - 1) {
            complete++;
            stopsTotal += stopped;
            if (cleanAfterFirst.getOrDefault(left.id(), false)) {
                cleanPasses++;
            }
            return;
        }
        pending.add(new Pending(now + travel, k + 1, left.id(),
                now + travel - offsets[k + 1]));
    }

    private void deliver() {
        while (!pending.isEmpty() && pending.peek().due() <= now) {
            Pending next = pending.poll();
            junctions.get(next.target()).enqueue(Movement.S_THROUGH, next.id(),
                    next.localArrival());
        }
    }

    public void run(double seconds) {
        double end = now + seconds;
        while (now < end) {
            step();
        }
    }

    public long completePasses() {
        return complete;
    }

    public long cleanPasses() {
        return cleanPasses;
    }

    public double cleanShare() {
        return complete == 0 ? 0 : (double) cleanPasses / complete;
    }

    /** Share of through vehicles that never stopped downstream of junction one. */
    public double survival() {
        return complete == 0 ? 0 : (double) cleanPasses / complete;
    }

    public long cleanFirst() {
        return cleanFirst;
    }

    public double averageStops() {
        return complete == 0 ? 0 : (double) stopsTotal / complete;
    }

    public Metrics arterial() {
        return arterial;
    }

    public double now() {
        return now;
    }

    public Simulator junction(int index) {
        return junctions.get(index);
    }
}
