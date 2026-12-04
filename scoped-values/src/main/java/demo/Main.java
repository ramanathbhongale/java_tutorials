package demo;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        RequestScope.Report report = RequestScope.run();
        RequestScope.print(report);
        System.out.println();
        System.out.println("the tenant ended with the block, not the thread.");
    }
}
