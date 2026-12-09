package io.learning.traffic;

/** A vehicle waiting to cross the junction. Immutable, so the queue is easy to reason about. */
public record Vehicle(long id, Movement movement, double arrivedAt) {
}
