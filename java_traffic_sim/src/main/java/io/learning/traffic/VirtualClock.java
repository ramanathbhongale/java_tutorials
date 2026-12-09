package io.learning.traffic;

/** No sleeping: ten simulated minutes cost the time of the loop. */
public final class VirtualClock implements Clock {

    private double now;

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
