package io.learning.agentic.ep03;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep03.Main */
public final class Main {

    public static void main(String[] args) {
        triageValidatesAtTheEdge();
        ticketRejectsEmptyInput();
        System.out.println("ep03 self-check passed");
    }

    private static void triageValidatesAtTheEdge() {
        var ok = new Triage("P2", "payments", "card decline reported twice");
        assert ok.priority().equals("P2");

        try {
            new Triage("urgent", "payments", "bad priority");
            throw new AssertionError("a free-text priority must be rejected");
        } catch (IllegalArgumentException expected) {
            // the pipeline parks the item instead of guessing
        }
    }

    private static void ticketRejectsEmptyInput() {
        try {
            new Ticket("T-1", "  ");
            throw new AssertionError("empty report must be rejected before the loop");
        } catch (IllegalArgumentException expected) {
            // fail closed, not open
        }
    }

    private Main() {
    }
}
