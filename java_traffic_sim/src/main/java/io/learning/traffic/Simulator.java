package io.learning.traffic;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Deterministic junction simulation on a virtual clock.
 * No sleeps, no threads: one tick is one method call, so a 10 minute run is a
 * loop and a rerun with the same seed is identical.
 */
public final class Simulator {

    /** 20 ticks per second, so a recorded run is smooth without interpolation. */
    public static final double TICK = 0.05;

    private static final double GAP_SECONDS = 2.0;
    private static final double THROUGH_HEADWAY = 1.8;
    private static final double LEFT_HEADWAY = 2.4;
    private static final double RIGHT_HEADWAY = 1.6;
    private static final double PEDESTRIAN_HEADWAY = 1.2;

    private static final double THROUGH_RATE = 0.10;
    private static final double LEFT_RATE = 0.035;
    private static final double RIGHT_RATE = 0.07;
    private static final double PEDESTRIAN_RATE = 0.10;
    private static final double ROAD_LIFE = 9.0;

    public record Pedestrian(long id, double arrivedAt) {
    }

    /** A vehicle that has left the stop line, with what it waited. */
    public record OnRoad(long id, Movement movement, double releasedAt,
                         double waited) {
    }

    /** A pedestrian on a crosswalk. Four crossings, walked in both directions. */
    public record Walker(int crossing, boolean forward, double releasedAt) {
    }

    private final Random random;
    private final Policy policy;
    private final Clock clock;
    private final Signal signal = new Signal();
    private final Metrics metrics = new Metrics();

    private final Map<Movement, Deque<Vehicle>> queues = new EnumMap<>(Movement.class);
    private final double[] nextArrival = new double[Movement.values().length];
    private final double[] nextRelease = new double[Movement.values().length];
    private final Deque<Pedestrian> pedestrians = new ArrayDeque<>();

    private final List<OnRoad> onRoad = new ArrayList<>();
    private final List<OnRoad> departed = new ArrayList<>();
    private final Set<Movement> suppressed;
    private final double demand;
    private final List<Walker> walkers = new ArrayList<>();

    private double pedestrianNextArrival;
    private double pedestrianNextRelease;
    private long nextVehicleId = 1;
    private long nextPedestrianId = 1;

    private double now;
    private long digest = 0x9E3779B97F4A7C15L;
    private double phaseEndsAt;
    private boolean gap;
    private int cycleIndex;

    public Simulator(long seed, Policy policy) {
        this(Clock.virtual(), seed, policy);
    }

    public Simulator(long seed, Policy policy, Set<Movement> suppressed,
                     double demand) {
        this(Clock.virtual(), seed, policy, suppressed, demand);
    }

    public Simulator(Clock clock, long seed, Policy policy) {
        this(clock, seed, policy, Set.of());
    }

    public Simulator(Clock clock, long seed, Policy policy,
                     Set<Movement> suppressed) {
        this(clock, seed, policy, suppressed, 1.0);
    }

    public Simulator(Clock clock, long seed, Policy policy,
                     Set<Movement> suppressed, double demand) {
        this.clock = clock;
        this.random = new Random(seed);
        this.policy = policy;
        this.suppressed = suppressed;
        this.demand = demand;
        for (Movement movement : Movement.values()) {
            queues.put(movement, new ArrayDeque<>());
            nextArrival[movement.ordinal()] =
                    clock.now() + exponential(arrivalRate(movement) * demand);
        }
        pedestrianNextArrival = clock.now() + exponential(PEDESTRIAN_RATE * demand);
        enterPhase(Phase.CYCLE.get(0));
    }

    public void step() {
        clock.advance(TICK);
        now = clock.now();
        arrive();
        releaseVehicles();
        releasePedestrians();
        if (now >= phaseEndsAt) {
            if (!gap) {
                gap = true;
                phaseEndsAt = now + GAP_SECONDS;
            } else {
                cycleIndex = (cycleIndex + 1) % Phase.CYCLE.size();
                enterPhase(Phase.CYCLE.get(cycleIndex));
            }
        }
        prune();
        digest = mix(digest, now);
        digest = mix(digest, Phase.CYCLE.indexOf(phase()));
        digest = mix(digest, metrics.vehiclesServed());
        digest = mix(digest, totalWaiting());
        digest = mix(digest, pedestriansWaiting());
    }

    /** Order sensitive hash of the run so far: same seed, same digest. */
    public long digest() {
        return digest;
    }

    private static long mix(long hash, double value) {
        return mix(hash, Double.doubleToLongBits(value));
    }

    private static long mix(long hash, long value) {
        long h = hash ^ value;
        h *= 0x100000001B3L;
        return h ^ (h >>> 29);
    }

    public void run(double seconds) {
        double end = now + seconds;
        while (now < end) {
            step();
        }
    }

    private void enterPhase(Phase phase) {
        signal.activate(phase, now);
        gap = false;
        Reading reading = new Reading(phase, waitingIn(phase), totalWaiting(),
                pedestriansWaiting(), now);
        phaseEndsAt = now + policy.greenFor(reading);
    }

    private void arrive() {
        for (Movement movement : Movement.values()) {
            if (suppressed.contains(movement)) {
                continue;
            }
            int index = movement.ordinal();
            while (now >= nextArrival[index]) {
                queues.get(movement).add(
                        new Vehicle(nextVehicleId++, movement, nextArrival[index]));
                nextArrival[index] += exponential(arrivalRate(movement));
            }
        }
        while (now >= pedestrianNextArrival) {
            pedestrians.add(new Pedestrian(nextPedestrianId++, pedestrianNextArrival));
            pedestrianNextArrival += exponential(PEDESTRIAN_RATE);
        }
    }

    private void releaseVehicles() {
        if (gap) {
            return;
        }
        for (Movement movement : signal.current().movements()) {
            Deque<Vehicle> queue = queues.get(movement);
            int index = movement.ordinal();
            if (queue.isEmpty() || now < nextRelease[index]) {
                continue;
            }
            Vehicle vehicle = queue.poll();
            double waited = now - vehicle.arrivedAt();
            metrics.vehicleServed(waited);
            OnRoad left = new OnRoad(vehicle.id(), movement, now, waited);
            onRoad.add(left);
            departed.add(left);
            nextRelease[index] = now + headway(movement);
        }
    }

    private void releasePedestrians() {
        if (gap || signal.current() != Phase.SCATTER) {
            return;
        }
        while (!pedestrians.isEmpty() && now >= pedestrianNextRelease) {
            Pedestrian pedestrian = pedestrians.poll();
            metrics.pedestrianServed(now - pedestrian.arrivedAt());
            walkers.add(new Walker((int) (pedestrian.id() % 4),
                    (pedestrian.id() / 4) % 2 == 0, now));
            pedestrianNextRelease = now + PEDESTRIAN_HEADWAY;
        }
    }

    private void prune() {
        onRoad.removeIf(v -> now - v.releasedAt() > ROAD_LIFE);
        walkers.removeIf(w -> now - w.releasedAt() > 6);
    }

    private static double arrivalRate(Movement movement) {
        return switch (movement.turn()) {
            case THROUGH -> THROUGH_RATE;
            case LEFT -> LEFT_RATE;
            case RIGHT -> RIGHT_RATE;
        };
    }

    private static double headway(Movement movement) {
        return switch (movement.turn()) {
            case THROUGH -> THROUGH_HEADWAY;
            case LEFT -> LEFT_HEADWAY;
            case RIGHT -> RIGHT_HEADWAY;
        };
    }

    private double exponential(double rate) {
        return -Math.log(1 - random.nextDouble()) / rate;
    }

    public int waiting(Movement movement) {
        return queues.get(movement).size();
    }

    public int waitingIn(Phase phase) {
        return phase.movements().stream().mapToInt(this::waiting).sum();
    }

    public int totalWaiting() {
        return queues.values().stream().mapToInt(Deque::size).sum();
    }

    public int pedestriansWaiting() {
        return pedestrians.size();
    }

    public List<OnRoad> onRoad() {
        return onRoad;
    }

    /** Vehicles released since the last drain, for a corridor to collect. */
    public List<OnRoad> departures() {
        return departed;
    }

    /** Queue a vehicle that arrived from upstream, waiting until it is served. */
    public void enqueue(Movement movement, long id, double arrivedAt) {
        queues.get(movement).add(new Vehicle(id, movement, arrivedAt));
    }

    public List<Walker> walkers() {
        return walkers;
    }

    public boolean isGreen(Movement movement) {
        return !gap && signal.isGreen(movement);
    }

    public double now() {
        return now;
    }

    public Phase phase() {
        return signal.current();
    }

    public double phaseRemaining() {
        return Math.max(0, phaseEndsAt - now);
    }

    public boolean inGap() {
        return gap;
    }

    public String policyName() {
        return policy.name();
    }

    public String clockName() {
        return clock.name();
    }

    public Metrics metrics() {
        return metrics;
    }
}
