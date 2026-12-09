package io.learning.traffic;

/**
 * One detector reading, taken the moment a phase turns green.
 *
 * A real junction has inductive loops under the lanes. This engine already
 * holds the queues, so the detector is a query and the reading is the only
 * thing a policy is allowed to see. Nothing else about the simulator is
 * visible here, which is why a policy can be tested with a single object.
 */
public record Reading(Phase phase, int waitingHere, int waitingTotal,
                      int walkersWaiting, double second) {

    public Reading {
        if (waitingHere < 0 || waitingTotal < waitingHere || walkersWaiting < 0) {
            throw new IllegalArgumentException("inconsistent reading: " + this);
        }
    }

    /** Vehicles waiting outside the phase that holds the green. */
    public int waitingElsewhere() {
        return waitingTotal - waitingHere;
    }

    public boolean walkersStranded() {
        return walkersWaiting > 0;
    }
}
