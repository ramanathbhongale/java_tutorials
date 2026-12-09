package io.learning.traffic;

/**
 * Decides how long a phase stays green, given what is waiting.
 * The extension uses the queue at phase start, a documented simplification:
 * a real controller also reads detectors during the green.
 */
public interface Policy {

    String name();

    double greenFor(Phase phase, int waitingHere, int waitingTotal);
}
