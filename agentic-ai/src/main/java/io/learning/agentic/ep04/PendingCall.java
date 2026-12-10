package io.learning.agentic.ep04;

/** A call that was decided but not confirmed, plus the key that makes it safe to retry. */
public record PendingCall(String tool, String input, String idempotencyKey) {}
