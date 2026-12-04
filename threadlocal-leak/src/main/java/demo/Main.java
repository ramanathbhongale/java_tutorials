package demo;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        TenantContext.Report report = TenantContext.run();
        TenantContext.print(report);
        System.out.println();
        System.out.printf("request two was served as tenant %s.%n", report.leakySecond());
    }
}
