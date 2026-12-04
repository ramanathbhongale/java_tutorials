package demo;

public final class Check {

    private Check() {
    }

    public static void main(String[] args) throws Exception {
        RequestScope.Report report = RequestScope.run();

        if (!"acme".equals(report.inside())) {
            throw new AssertionError("bound request should read acme, got " + report.inside());
        }
        if (!"globex".equals(report.nested())) {
            throw new AssertionError("nested binding should read globex, got " + report.nested());
        }
        if (!"acme".equals(report.restored())) {
            throw new AssertionError("outer binding should be restored, got " + report.restored());
        }
        if (!"acme".equals(report.forked())) {
            throw new AssertionError("forked task should see acme, got " + report.forked());
        }
        if (report.boundAfterRun()) {
            throw new AssertionError("tenant should be unbound after run");
        }
        if (report.boundedAfterRun()) {
            throw new AssertionError("tenant should not be readable after run");
        }

        System.out.println("CHECK OK: acme inside, globex nested, acme restored, acme in fork; "
                + "unbound after the block");
    }
}
