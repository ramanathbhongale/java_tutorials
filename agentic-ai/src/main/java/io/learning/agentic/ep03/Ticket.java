package io.learning.agentic.ep03;

/** Input to the agentic step. The pipeline builds it; the loop cannot reshape it. */
public record Ticket(String id, String report) {

    public Ticket {
        if (id == null || id.isBlank() || report == null || report.isBlank()) {
            throw new IllegalArgumentException("ticket id and report are required");
        }
    }
}
