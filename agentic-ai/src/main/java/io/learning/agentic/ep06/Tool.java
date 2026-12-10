package io.learning.agentic.ep06;

/**
 * Two kinds of tool, told apart by type rather than by review.
 * A reader may be forked; a writer changes the world and must run in line.
 */
public sealed interface Tool permits Tool.Reader, Tool.Writer {

    String name();

    String run(String input);

    /** No side effects. Safe to fan out and safe to retry. */
    non-sealed interface Reader extends Tool {}

    /** Changes state. Runs serially, and needs an idempotency key. */
    non-sealed interface Writer extends Tool {}
}
