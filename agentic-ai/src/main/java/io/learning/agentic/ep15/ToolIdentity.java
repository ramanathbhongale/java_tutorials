package io.learning.agentic.ep15;

/** Each tool gets its own identity and scope. The code runner gets none at all. */
public record ToolIdentity(String tool, String scope) {

    public ToolIdentity {
        if (tool == null || tool.isBlank()) {
            throw new IllegalArgumentException("tool is required");
        }
        if (tool.equals("run_code") && scope != null) {
            throw new IllegalArgumentException("run_code must not carry credentials");
        }
        if (!tool.equals("run_code") && (scope == null || scope.isBlank())) {
            throw new IllegalArgumentException("every other tool needs a scope");
        }
    }

    public boolean hasCredentials() {
        return scope != null;
    }
}
