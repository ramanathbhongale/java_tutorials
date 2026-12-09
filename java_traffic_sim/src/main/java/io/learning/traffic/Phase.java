package io.learning.traffic;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * A safe set of movements that may be green together.
 * The pedestrian scatter phase releases walkers while every vehicle light is red.
 */
public record Phase(String id, Set<Movement> movements) {

    public Phase {
        if (!safe(movements)) {
            throw new IllegalArgumentException("unsafe phase: " + id);
        }
    }

    public static boolean safe(Set<Movement> movements) {
        Movement[] ms = movements.toArray(Movement[]::new);
        for (int i = 0; i < ms.length; i++) {
            for (int j = i + 1; j < ms.length; j++) {
                if (Movement.conflict(ms[i], ms[j])) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean isVehiclePhase() {
        return !movements.isEmpty();
    }

    public static final Phase NS_STRAIGHT = new Phase("NS straight", EnumSet.of(
            Movement.N_THROUGH, Movement.S_THROUGH,
            Movement.N_RIGHT, Movement.S_RIGHT));
    public static final Phase NS_LEFT = new Phase("NS left", EnumSet.of(
            Movement.N_LEFT, Movement.S_LEFT));
    public static final Phase EW_STRAIGHT = new Phase("EW straight", EnumSet.of(
            Movement.E_THROUGH, Movement.W_THROUGH,
            Movement.E_RIGHT, Movement.W_RIGHT));
    public static final Phase EW_LEFT = new Phase("EW left", EnumSet.of(
            Movement.E_LEFT, Movement.W_LEFT));
    public static final Phase SCATTER = new Phase("Walkers", EnumSet.noneOf(Movement.class));

    public static final List<Phase> CYCLE =
            List.of(NS_STRAIGHT, NS_LEFT, EW_STRAIGHT, EW_LEFT, SCATTER);
}
