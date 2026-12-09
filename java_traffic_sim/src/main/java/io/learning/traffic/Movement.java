package io.learning.traffic;

/**
 * A turning movement at a four-way junction: an approach plus a turn.
 * Right-hand traffic, so a left turn crosses the opposing flow and a right
 * turn merges into the perpendicular road.
 */
public enum Movement {
    N_THROUGH(Axis.NS, Turn.THROUGH, 'N'),
    N_LEFT(Axis.NS, Turn.LEFT, 'N'),
    N_RIGHT(Axis.NS, Turn.RIGHT, 'N'),
    S_THROUGH(Axis.NS, Turn.THROUGH, 'S'),
    S_LEFT(Axis.NS, Turn.LEFT, 'S'),
    S_RIGHT(Axis.NS, Turn.RIGHT, 'S'),
    E_THROUGH(Axis.EW, Turn.THROUGH, 'E'),
    E_LEFT(Axis.EW, Turn.LEFT, 'E'),
    E_RIGHT(Axis.EW, Turn.RIGHT, 'E'),
    W_THROUGH(Axis.EW, Turn.THROUGH, 'W'),
    W_LEFT(Axis.EW, Turn.LEFT, 'W'),
    W_RIGHT(Axis.EW, Turn.RIGHT, 'W');

    public enum Axis { NS, EW }

    public enum Turn { THROUGH, LEFT, RIGHT }

    private final Axis axis;
    private final Turn turn;
    private final char approach;

    Movement(Axis axis, Turn turn, char approach) {
        this.axis = axis;
        this.turn = turn;
        this.approach = approach;
    }

    public Axis axis() {
        return axis;
    }

    public Turn turn() {
        return turn;
    }

    public char approach() {
        return approach;
    }

    /**
     * Conservative conflict model, three rules:
     * movements on different axes always conflict, because a green on one road
     * blocks the other; opposing left turns pass each other; a left turn
     * conflicts with the opposing through and right traffic, which it crosses.
     * Same approach never conflicts: those lanes run side by side.
     */
    public static boolean conflict(Movement a, Movement b) {
        if (a == b || a.approach == b.approach) {
            return false;
        }
        if (a.axis != b.axis) {
            return true;
        }
        boolean aLeft = a.turn == Turn.LEFT;
        boolean bLeft = b.turn == Turn.LEFT;
        if (aLeft && bLeft) {
            return false;
        }
        return aLeft || bLeft;
    }
}
