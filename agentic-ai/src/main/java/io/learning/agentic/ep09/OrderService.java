package io.learning.agentic.ep09;

/**
 * The core sits behind a port and holds no model reference. The agent is at the
 * edge; it asks for a quote, it never computes one.
 */
public final class OrderService {

    private final PricingPolicy policy;

    public OrderService(PricingPolicy policy) {
        this.policy = policy;
    }

    public long quote(int quantity, long unitCents) {
        if (quantity < 1) {
            throw new IllegalArgumentException("quantity must be at least 1");
        }
        return policy.priceCents(quantity, unitCents);
    }

    /** Ten percent off at ten or more, the boring rule a model must not decide. */
    public static PricingPolicy bulkDiscount() {
        return (quantity, unitCents) -> {
            long raw = quantity * unitCents;
            return quantity >= 10 ? raw * 90 / 100 : raw;
        };
    }
}
