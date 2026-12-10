package io.learning.agentic.ep21;

import java.time.Instant;
import java.util.Map;

/**
 * Logs must answer who, what, why, on which model, with which tool. A record
 * that is missing any of those cannot survive an audit, because it cannot
 * explain the decision it recorded.
 */
public record AuditRecord(
        String runId,
        String actor,
        String action,
        String reason,
        String modelId,
        String tool,
        String serverId,
        Instant at,
        Map<String, String> evidence) {

    public AuditRecord {
        require(runId, "runId");
        require(actor, "actor");
        require(action, "action");
        require(reason, "reason");
        require(modelId, "modelId");
        require(at == null ? null : "set", "at");
        evidence = Map.copyOf(evidence == null ? Map.of() : evidence);
    }

    private static void require(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("audit record is incomplete: " + field);
        }
    }

    /** The four questions an auditor asks, answered in one line, server included. */
    public String summary() {
        return actor + " ran " + action + " via " + (tool == null ? "no tool" : tool)
                + (serverId == null ? "" : "@" + serverId)
                + " on " + modelId + " because " + reason;
    }
}
