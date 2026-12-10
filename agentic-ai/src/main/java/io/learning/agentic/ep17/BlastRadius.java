package io.learning.agentic.ep17;

import java.util.List;

/**
 * Inventory for the risk register: what is the worst thing an injected
 * instruction could do with this tool?
 */
public final class BlastRadius {

    public enum Severity {
        LOW, MEDIUM, HIGH
    }

    public record Tool(String name, Severity severity, String worstCase) {
    }

    public static Severity classify(boolean writes, boolean reversible, boolean reachesOutside) {
        if (!writes) {
            return Severity.LOW;
        }
        if (!reversible || reachesOutside) {
            return Severity.HIGH;
        }
        return Severity.MEDIUM;
    }

    public static List<Tool> sorted(List<Tool> tools) {
        return tools.stream()
                .sorted((a, b) -> b.severity().compareTo(a.severity()))
                .toList();
    }
}
