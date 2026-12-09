package io.learning.traffic;

/** No sleeping: ten simulated minutes cost the time of the loop. */
public final class VirtualClock implements Clock {

    private double now;

    public VirtualClock() {
        this(0);
    }

    /** A clock that already holds a local time, used to offset a corridor. */
    public VirtualClock(double start) {
        this.now = start;
    }

    @Override
    public double now() {
        return now;
    }

    @Override
    public void advance(double seconds) {
        now += seconds;
    }

    @Override
    public String name() {
        return "virtual";
    }
}
