package io.learning.traffic;

/**
 * The object that turns a light green. Safety is enforced by Phase at
 * construction, so every Phase in existence is safe.
 */
public final class Signal {

    private Phase current = Phase.SCATTER;
    private double enteredAt;

    public Phase current() {
        return current;
    }

    public double elapsed(double now) {
        return now - enteredAt;
    }

    public boolean isGreen(Movement movement) {
        return current.movements().contains(movement);
    }

    public void activate(Phase phase, double now) {
        // Phase already validates its own movements, so a green set is safe
        // by construction. One enforcement point, not three.
        this.current = phase;
        this.enteredAt = now;
    }
}
