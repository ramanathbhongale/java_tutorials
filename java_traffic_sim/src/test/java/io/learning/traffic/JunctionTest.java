package io.learning.traffic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class JunctionTest {

    @Test
    @DisplayName("every phase in the cycle is internally safe")
    void phasesAreSafe() {
        for (Phase phase : Phase.CYCLE) {
            assertTrue(Phase.safe(phase.movements()), phase.id());
        }
    }

    @Test
    @DisplayName("conflict rules match right-hand traffic")
    void conflicts() {
        assertTrue(Movement.conflict(Movement.N_THROUGH, Movement.E_THROUGH));
        assertFalse(Movement.conflict(Movement.N_THROUGH, Movement.S_THROUGH));
        assertTrue(Movement.conflict(Movement.N_LEFT, Movement.S_THROUGH),
                "a left turn crosses the opposing through");
        assertFalse(Movement.conflict(Movement.N_LEFT, Movement.S_LEFT),
                "opposing left turns pass each other");
        assertFalse(Movement.conflict(Movement.N_THROUGH, Movement.N_LEFT),
                "same approach, different lanes");
        assertFalse(Movement.conflict(Movement.N_RIGHT, Movement.S_THROUGH),
                "a right turn does not cross the opposing through");
        assertTrue(Movement.conflict(Movement.N_RIGHT, Movement.E_THROUGH),
                "a right turn merges into the perpendicular road");
        assertTrue(Movement.conflict(Movement.N_RIGHT, Movement.S_LEFT),
                "a left turn sweeps across a right turn");
    }

    @Test
    @DisplayName("twelve movements, three per approach and direction")
    void twelveMovements() {
        assertEquals(12, Movement.values().length);
        for (Movement movement : Movement.values()) {
            assertTrue(movement.approach() == 'N' || movement.approach() == 'S'
                    || movement.approach() == 'E' || movement.approach() == 'W');
        }
    }

    @Test
    @DisplayName("an unsafe phase is rejected at construction")
    void unsafePhaseRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Phase(
                "broken", Set.of(Movement.N_THROUGH, Movement.E_THROUGH)));
    }

    @Test
    @DisplayName("the active phase is always safe during a long run")
    void activePhaseStaysSafe() {
        Simulator simulator = new Simulator(9, new AdaptivePolicy());
        for (int i = 0; i < 1200; i++) {
            simulator.step();
            assertTrue(Phase.safe(simulator.phase().movements()),
                    simulator.phase().id());
        }
    }

    @Test
    @DisplayName("same seed replays the same simulation, digest for digest")
    void deterministic() {
        Simulator first = new Simulator(7, new AdaptivePolicy());
        Simulator second = new Simulator(7, new AdaptivePolicy());
        first.run(120);
        second.run(120);
        assertEquals(first.metrics().vehiclesServed(),
                second.metrics().vehiclesServed());
        assertEquals(first.metrics().averageVehicleWait(),
                second.metrics().averageVehicleWait(), 1e-9);
        assertEquals(first.digest(), second.digest(),
                "the whole run must replay, not just the totals");
    }

    @Test
    @DisplayName("a real clock changes the pace, not the result")
    void realClockMatchesVirtual() {
        Simulator paced = new Simulator(Clock.real(), 5, new FixedPolicy());
        Simulator fast = new Simulator(Clock.virtual(), 5, new FixedPolicy());
        paced.run(1);
        fast.run(1);
        assertEquals(fast.digest(), paced.digest());
        assertEquals(1.0, paced.now(), 1e-9);
    }

    @Test
    @DisplayName("a different seed breaks the replay")
    void digestDiffersBySeed() {
        Simulator one = new Simulator(1, new AdaptivePolicy());
        Simulator two = new Simulator(2, new AdaptivePolicy());
        one.run(60);
        two.run(60);
        assertNotEquals(one.digest(), two.digest());
    }

    @Test
    @DisplayName("queues never go negative and cars keep moving")
    void queuesNeverNegative() {
        Simulator simulator = new Simulator(3, new FixedPolicy());
        int seenOnRoad = 0;
        for (int i = 0; i < 600; i++) {
            simulator.step();
            seenOnRoad += simulator.onRoad().size();
            for (Movement movement : Movement.values()) {
                assertTrue(simulator.waiting(movement) >= 0, movement.name());
            }
        }
        assertTrue(seenOnRoad > 0, "no vehicle ever left the stop line");
    }

    @Test
    @DisplayName("no movement waits forever under adaptive control")
    void noStarvation() {
        Simulator simulator = new Simulator(11, new AdaptivePolicy());
        simulator.run(600);
        assertTrue(simulator.metrics().maxVehicleWait() < 300,
                "max wait " + simulator.metrics().maxVehicleWait());
        assertTrue(simulator.metrics().vehiclesServed() > 100);
    }

    @Test
    @DisplayName("a pedestrian phase clears the walkers")
    void pedestriansCleared() {
        Simulator simulator = new Simulator(5, new FixedPolicy());
        simulator.run(600);
        assertTrue(simulator.metrics().pedestriansServed() > 10);
    }

    @Test
    @DisplayName("a reading cannot claim more waiting than the total")
    void readingIsConsistent() {
        assertThrows(IllegalArgumentException.class,
                () -> new Reading(Phase.NS_STRAIGHT, 9, 4, 0, 0));
        Reading reading = new Reading(Phase.NS_STRAIGHT, 3, 10, 2, 12.5);
        assertEquals(7, reading.waitingElsewhere());
        assertTrue(reading.walkersStranded());
    }

    @Test
    @DisplayName("adaptive green follows the share of the queue, within bounds")
    void adaptiveFollowsDemand() {
        AdaptivePolicy policy = new AdaptivePolicy();
        Reading quiet = new Reading(Phase.NS_STRAIGHT, 2, 20, 0, 0);
        Reading busy = new Reading(Phase.NS_STRAIGHT, 16, 20, 0, 0);
        assertTrue(policy.greenFor(busy) > policy.greenFor(quiet));
        assertEquals(4, policy.greenFor(quiet), 1e-9, "lower bound");
        assertEquals(18, policy.greenFor(busy), 1e-9, "upper bound");
        assertEquals(6, policy.greenFor(new Reading(Phase.SCATTER, 0, 20, 8, 0)));
    }

    @Test
    @DisplayName("fair policy counts walkers as demand")
    void fairPolicySeesWalkers() {
        FairPolicy policy = new FairPolicy();
        Reading crowd = new Reading(Phase.SCATTER, 0, 10, 12, 0);
        assertTrue(policy.greenFor(crowd) > 4, "walkers must earn more than the floor");
        Reading empty = new Reading(Phase.SCATTER, 0, 10, 0, 0);
        assertEquals(4, policy.greenFor(empty), 1e-9);
        Reading busy = new Reading(Phase.NS_STRAIGHT, 20, 20, 12, 0);
        assertTrue(policy.greenFor(busy) < 18, "walkers take a share of the pool");
    }

    @Test
    @DisplayName("walkers stop starving under the fair policy")
    void fairPolicyFixesPedestrians() {
        Simulator adaptive = new Simulator(42, new AdaptivePolicy());
        Simulator fair = new Simulator(42, new FairPolicy());
        adaptive.run(1800);
        fair.run(1800);
        assertTrue(fair.metrics().averagePedestrianWait()
                        < adaptive.metrics().averagePedestrianWait() / 4,
                "fair " + fair.metrics().averagePedestrianWait()
                        + " vs adaptive " + adaptive.metrics().averagePedestrianWait());
        assertTrue(fair.metrics().p95VehicleWait() < 65,
                "vehicle tail " + fair.metrics().p95VehicleWait());
        assertEquals(0x22dcde5db73498ddL, fair.digest());
    }

    @Test
    @DisplayName("the corridor needs the offset, and the offset needs the travel time")
    void corridorWave() {
        Corridor flat = new Corridor(42, new FixedPolicy(), 0);
        Corridor wave = new Corridor(42, new FixedPolicy(), 20);
        flat.run(900);
        wave.run(900);
        assertEquals(0, flat.cleanPasses(), "offset 0 must not form a wave");
        assertEquals(1.0, wave.survival(), 1e-9,
                "offset = travel time must carry the platoon");
        assertTrue(wave.averageStops() < flat.averageStops() - 1.5);
    }

    @Test
    @DisplayName("adaptive control never finds the wave")
    void adaptiveBreaksTheWave() {
        double best = 0;
        for (int offset = 0; offset <= 40; offset += 5) {
            Corridor adaptive = new Corridor(42, new AdaptivePolicy(), offset);
            adaptive.run(900);
            best = Math.max(best, adaptive.survival());
        }
        assertTrue(best < 0.9, "adaptive best survival " + best);
    }

    @Test
    @DisplayName("a table trained on vehicles beats fixed timing, on demand it never saw")
    void learnedTableBeatsFixed() {
        TablePolicy learned = Trainer.train(new long[]{17, 23, 29}, 0.55, 600, 0.1);
        Simulator sim = new Simulator(Clock.virtual(), 42L, learned,
                java.util.Set.of(), 0.55);
        sim.run(600);
        Simulator fixed = new Simulator(Clock.virtual(), 42L, new FixedPolicy(),
                java.util.Set.of(), 0.55);
        fixed.run(600);
        assertTrue(learned.table().size() < 30,
                "unvisited states must not be stored: " + learned.table().size());
        assertTrue(sim.metrics().averageVehicleWait()
                        < fixed.metrics().averageVehicleWait(),
                "learned " + sim.metrics().averageVehicleWait()
                        + " fixed " + fixed.metrics().averageVehicleWait());
    }

    @Test
    @DisplayName("a state the table never saw falls back, and we can count it")
    void unseenStateFallsBack() {
        TablePolicy learned = Trainer.train(new long[]{17, 23, 29}, 0.55, 600, 0.1);
        Simulator sim = new Simulator(Clock.virtual(), 42L, learned,
                java.util.Set.of(), 1.65);
        sim.run(600);
        assertTrue(learned.unseenShare() > 0,
                "shifted demand should reach states training never visited");
        assertEquals(learned.fallback(), learned.greenFor(
                new Reading(Phase.NS_STRAIGHT, 999, 999, 0, 0)), 1e-9);
    }

    @Test
    @DisplayName("the detector refactor did not move behaviour")
    void digestUnchangedByRefactor() {
        Simulator adaptive = new Simulator(42, new AdaptivePolicy());
        Simulator fixed = new Simulator(42, new FixedPolicy());
        adaptive.run(1800);
        fixed.run(1800);
        assertEquals(0xe62d03d91ea22c7cL, adaptive.digest(),
                "adaptive run changed: did the policy decisions move?");
        assertEquals(0x3b8d272321dff343L, fixed.digest());
    }
}
