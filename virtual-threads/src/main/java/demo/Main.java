package demo;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        Workload.Result platform = Workload.run("platform", 4, 32, 200);
        Workload.Result virtual = Workload.run("virtual", 0, 32, 200);

        Workload.print(platform);
        System.out.println();
        Workload.print(virtual);
        System.out.println();
        System.out.printf("Same work. %.2f s became %.2f s.%n",
                platform.elapsedMs() / 1000.0, virtual.elapsedMs() / 1000.0);
    }
}
