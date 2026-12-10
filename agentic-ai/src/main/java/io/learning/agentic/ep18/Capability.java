package io.learning.agentic.ep18;

import java.time.Instant;
import java.util.Set;

/**
 * Authorise the call, not the agent. A capability names one action, on one
 * resource, for a short window, and never carries more than that.
 */
public record Capability(String subject, String action, String resource, Instant expiresAt) {

    private static final Set<String> ALLOWED_ACTIONS = Set.of("read", "write", "refund", "send");

    public Capability {
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("subject is required");
        }
        if (action == null || !ALLOWED_ACTIONS.contains(action)) {
            throw new IllegalArgumentException("action not allow-listed: " + action);
        }
        if (resource == null || resource.isBlank()) {
            throw new IllegalArgumentException("resource is required");
        }
        if (expiresAt == null) {
            throw new IllegalArgumentException("a capability without an expiry is a password");
        }
    }

    public static Capability grant(String subject, String action, String resource, java.time.Duration ttl) {
        if (ttl.isNegative() || ttl.isZero()) {
            throw new IllegalArgumentException("ttl must be positive");
        }
        return new Capability(subject, action, resource, Instant.now().plus(ttl));
    }
}
