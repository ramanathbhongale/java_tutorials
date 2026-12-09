package io.learning.traffic;

/**
 * Decides how long a phase stays green, given what the detectors saw when it
 * turned green.
 *
 * The reading is taken once, at phase start. A real actuated controller also
 * keeps sampling during the green and extends while cars keep arriving; that
 * is a deliberate simplification, named again in the episode.
 */
public interface Policy {

    /** Seconds of green for the phase described by this reading. */
    double greenFor(Reading reading);

    String name();
}
