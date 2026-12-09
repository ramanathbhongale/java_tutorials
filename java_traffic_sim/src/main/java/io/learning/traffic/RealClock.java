package io.learning.traffic;

/**
 * Same arithmetic as the virtual clock, plus a real pause per tick, so a run
 * can be watched at human speed. The pause is a pace, not an input: time still
 * advances by exactly the requested amount.
 */
public final class RealClock implements Clock {

    private double now;

    @Override
    public double now() {
        return now;
    }

    @Override
    public void advance(double seconds) {
        now += seconds;
        long millis = Math.round(seconds * 1000);
        if (millis <= 0) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public String name() {
        return "real";
    }
}
