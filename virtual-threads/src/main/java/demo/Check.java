package demo;

public final class Check {

    private Check() {
    }

    public static void main(String[] args) throws Exception {
        Workload.Result platform = Workload.run("platform", 4, 32, 200);
        Workload.Result virtual = Workload.run("virtual", 0, 32, 200);

        if (platform.completed() != 32 || virtual.completed() != 32) {
            throw new AssertionError("expected all 32 requests to finish in both runs");
        }
        if (platform.maxConcurrent() != 4) {
            throw new AssertionError("platform concurrency should be capped at 4");
        }
        if (virtual.maxConcurrent() != 32) {
            throw new AssertionError("virtual concurrency should reach 32");
        }
        if (platform.maxQueueWaitMs() < 100) {
            throw new AssertionError("platform run should show queue time");
        }
        if (virtual.maxQueueWaitMs() >= 100) {
            throw new AssertionError("virtual run should not queue for 100 ms");
        }
        if (virtual.elapsedMs() >= platform.elapsedMs() / 2) {
            throw new AssertionError("virtual run should finish in less than half the time");
        }

        System.out.println("CHECK OK: same 32 blocking tasks, 4 workers vs one virtual thread per task");
    }
}
