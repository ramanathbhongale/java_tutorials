package io.learning.agentic.ep07;

/** The type the model must fill. Free-form JSON parsed by hand is the silent bug. */
public record Answer(String claim, String source, int confidence) {

    public Answer {
        if (claim == null || claim.isBlank()) {
            throw new IllegalArgumentException("claim is required");
        }
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("source is required; an unsourced claim is a rumour");
        }
        if (confidence < 0 || confidence > 100) {
            throw new IllegalArgumentException("confidence must be 0..100, got " + confidence);
        }
    }
}
