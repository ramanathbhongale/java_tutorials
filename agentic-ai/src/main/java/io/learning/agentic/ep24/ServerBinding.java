package io.learning.agentic.ep24;

/**
 * A server is a party. Pin it, scope it, and record which one acted, because
 * the protocol standardises the wire and not the trust.
 */
public record ServerBinding(String serverId, String version, String scope, boolean readOnly) {

    public ServerBinding {
        if (serverId == null || serverId.isBlank()) {
            throw new IllegalArgumentException("serverId is required");
        }
        if (version == null || version.isBlank() || version.equals("latest")) {
            throw new IllegalArgumentException("pin the server version, 'latest' is not a version");
        }
        if (scope == null || scope.isBlank()) {
            throw new IllegalArgumentException("every server gets its own scope");
        }
    }

    /** A write-capable server needs a human gate on the action, not on the connection. */
    public boolean needsApprovalFor(String action) {
        return !readOnly && !action.equals("read");
    }
}
