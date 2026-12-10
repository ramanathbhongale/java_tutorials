package io.learning.agentic.ep09;

/** Domain logic. It runs with the model switched off, which is the whole point. */
public interface PricingPolicy {

    long priceCents(int quantity, long unitCents);
}
