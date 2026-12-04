package demo;

public final class Check {

    private Check() {
    }

    public static void main(String[] args) throws Exception {
        Transfer.Result opposite = Transfer.oppositeOrder(new Account(1, 100), new Account(2, 100), 100);
        Transfer.Result ordered = Transfer.orderedById(new Account(1, 100), new Account(2, 100), 100);

        if (opposite.completed() != 0) {
            throw new AssertionError("opposite order should complete nothing, got " + opposite.completed());
        }
        if (opposite.stuck() != 2) {
            throw new AssertionError("opposite order should leave both threads stuck, got " + opposite.stuck());
        }
        if (opposite.detectorSawDeadlock()) {
            throw new AssertionError("ThreadMXBean should not report virtual thread deadlocks on JDK 21");
        }
        if (ordered.completed() != 2) {
            throw new AssertionError("ordered run should complete both transfers, got " + ordered.completed());
        }
        if (ordered.stuck() != 0) {
            throw new AssertionError("ordered run should leave nothing stuck, got " + ordered.stuck());
        }
        if (ordered.elapsedMs() >= 1500) {
            throw new AssertionError("ordered run should be quick, got " + ordered.elapsedMs() + " ms");
        }

        System.out.println("CHECK OK: opposite order stuck 2 threads with no detector report; "
                + "ordered run completed 2 in " + ordered.elapsedMs() + " ms");
    }
}
