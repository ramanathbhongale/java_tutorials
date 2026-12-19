import java.lang.management.ManagementFactory;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public class Ep36 {
    public static void main(String[] args) throws Exception {
        if (args.length == 2 && args[0].equals("--probe")) {
            long mb = 1024L * 1024L;
            var heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
            System.out.println(args[1] + " flags: committed=" + heap.getCommitted() / mb
                + "m, max=" + heap.getMax() / mb + "m");
            return;
        }
        String source = System.getProperty("jdk.launcher.sourcefile", "Ep36.java");
        String java = Path.of(System.getProperty("java.home"), "bin",
            System.getProperty("os.name").toLowerCase().contains("win")
                ? "java.exe" : "java").toString();
        Process loose = new ProcessBuilder(java, "-Xms64m", "-Xmx256m", source,
            "--probe", "-Xms64m -Xmx256m").redirectErrorStream(true).start();
        Process equal = new ProcessBuilder(java, "-Xms64m", "-Xmx64m", source,
            "--probe", "-Xms64m -Xmx64m").redirectErrorStream(true).start();
        String looseOut = new String(loose.getInputStream().readAllBytes()).trim();
        String equalOut = new String(equal.getInputStream().readAllBytes()).trim();
        loose.waitFor(5, TimeUnit.SECONDS);
        equal.waitFor(5, TimeUnit.SECONDS);
        System.out.println("loose: " + looseOut);
        System.out.println("equal: " + equalOut);
    }
}
