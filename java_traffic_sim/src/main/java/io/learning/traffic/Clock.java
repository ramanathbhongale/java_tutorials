package io.learning.traffic;

/**
 * Paces the simulation loop and owns simulated time.
 *
 * The clock never feeds back into the arithmetic: both implementations
 * accumulate the time they are asked to advance, so the same seed produces
 * the same run whether it is paced by sleep or by nothing at all.
 */
public interface Clock {

    /** Simulated seconds since the run started. */
    double now();

    /** Move time forward, pacing the caller if this clock has a real budget. */
    void advance(double seconds);

    String name();

    static Clock virtual() {
        return new VirtualClock();
    }

    /** A virtual clock that starts at this local time. */
    static Clock virtual(double start) {
        return new VirtualClock(start);
    }

    static Clock real() {
        return new RealClock();
    }
}
