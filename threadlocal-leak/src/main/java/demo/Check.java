package demo;

public final class Check {

    private Check() {
    }

    public static void main(String[] args) throws Exception {
        TenantContext.Report report = TenantContext.run();

        if (!"acme".equals(report.leakySecond())) {
            throw new AssertionError("uncleared thread local should leak acme, got "
                    + report.leakySecond());
        }
        if (!"none".equals(report.fixedSecond())) {
            throw new AssertionError("finally cleanup should leave no tenant, got "
                    + report.fixedSecond());
        }
        if (!"acme".equals(report.inherited())) {
            throw new AssertionError("child virtual thread should inherit acme, got "
                    + report.inherited());
        }

        System.out.println("CHECK OK: stale tenant acme leaked across requests; "
                + "finally cleanup fixed it; child virtual thread inherited acme");
    }
}
