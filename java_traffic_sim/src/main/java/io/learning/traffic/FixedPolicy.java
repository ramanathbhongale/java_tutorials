package io.learning.traffic;

/** Fixed timing: the same green for every cycle, whatever is waiting. The baseline. */
public record FixedPolicy() implements Policy {

    public static final double THROUGH_GREEN = 10;
    public static final double LEFT_GREEN = 5;
    public static final double SCATTER_GREEN = 6;

    @Override
    public String name() {
        return "fixed";
    }

    @Override
    public double greenFor(Phase phase, int waitingHere, int waitingTotal) {
        if (phase == Phase.SCATTER) {
            return SCATTER_GREEN;
        }
        return isLeftPhase(phase) ? LEFT_GREEN : THROUGH_GREEN;
    }

    static boolean isLeftPhase(Phase phase) {
        return phase.movements().stream()
                .anyMatch(m -> m.turn() == Movement.Turn.LEFT);
    }
}
