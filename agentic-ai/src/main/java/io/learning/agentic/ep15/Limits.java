package io.learning.agentic.ep15;

/**
 * The four limits a sandbox needs before an agent may run code in it. Miss one
 * and it is not a sandbox, it is a slower way to give away the machine.
 *
 * @param network   true only when a package cache cannot do the job
 * @param hostPaths directories mounted from the host; empty means none
 * @param cpuMillis total CPU time, not wall-clock time
 * @param deadlineMillis wall-clock deadline for the whole step
 */
public record Limits(boolean network, java.util.List<String> hostPaths, long cpuMillis, long deadlineMillis) {

    public Limits {
        hostPaths = java.util.List.copyOf(java.util.Objects.requireNonNull(hostPaths, "hostPaths"));
        if (cpuMillis < 1 || deadlineMillis < 1) {
            throw new IllegalArgumentException("cpuMillis and deadlineMillis must be positive");
        }
        for (String path : hostPaths) {
            if (path.equals("/") || path.startsWith("/home") || path.startsWith("/etc")) {
                throw new IllegalArgumentException("refusing host mount: " + path);
            }
        }
    }

    public static Limits strict() {
        return new Limits(false, java.util.List.of(), 2_000, 30_000);
    }
}
