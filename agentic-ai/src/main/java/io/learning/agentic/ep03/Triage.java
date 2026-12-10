package io.learning.agentic.ep03;

/** The typed edge between the agentic step and the fixed pipeline. */
public record Triage(String priority, String owner, String reason) {

    public Triage {
        if (priority == null || !java.util.Set.of("P1", "P2", "P3").contains(priority)) {
            throw new IllegalArgumentException("priority must be P1, P2 or P3");
        }
        if (owner == null || owner.isBlank()) {
            throw new IllegalArgumentException("owner is required");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("reason is required");
        }
    }
}
