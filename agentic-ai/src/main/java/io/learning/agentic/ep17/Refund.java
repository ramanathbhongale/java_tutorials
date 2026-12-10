package io.learning.agentic.ep17;

/**
 * The tool is the boundary. Narrow arguments and an explicit cap decide what an
 * injected instruction can ask for, regardless of what the prompt says.
 */
public record Refund(String orderId, long amountCents) {

    public static final long CAP_CENTS = 10_000;

    public Refund {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("orderId is required");
        }
        if (amountCents <= 0 || amountCents > CAP_CENTS) {
            throw new IllegalArgumentException("refund outside policy: " + amountCents);
        }
    }
}
