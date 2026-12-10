package io.learning.agentic.ep18;

import java.time.Instant;
import java.util.List;

/**
 * Runs before the tool. The model proposes; this decides. Fewer, coarser
 * capabilities are easier to reason about than a permission matrix.
 */
public final class Authorizer {

    private final List<Capability> granted;
    private final Instant now;

    public Authorizer(List<Capability> granted) {
        this(granted, Instant.now());
    }

    Authorizer(List<Capability> granted, Instant now) {
        this.granted = List.copyOf(granted);
        this.now = now;
    }

    public void require(String action, String resource) {
        for (Capability capability : granted) {
            boolean matches = capability.action().equals(action) && capability.resource().equals(resource);
            if (matches && capability.expiresAt().isAfter(now)) {
                return;
            }
            if (matches) {
                throw new SecurityException("capability expired for " + action + " " + resource);
            }
        }
        throw new SecurityException("no capability for " + action + " " + resource);
    }
}
