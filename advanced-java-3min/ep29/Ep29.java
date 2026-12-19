import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;
import java.util.List;

public class Ep29 {
    static void report(String label) {
        List<MemoryPoolMXBean> pools = ManagementFactory.getMemoryPoolMXBeans();
        for (MemoryPoolMXBean pool : pools) {
            if (pool.getName().equals("Metaspace")) {
                long max = pool.getUsage().getMax();
                String cap = max < 0 ? "unlimited" : (max >> 20) + " MB";
                System.out.println(label + " metaspace max: " + cap);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("child")) {
            report("capped run:");
            return;
        }
        report("default run:");
        System.out.println("PermGen pool: absent since Java 8");
        String java = System.getProperty("java.home") + "/bin/java";
        Process child = new ProcessBuilder(java, "-XX:MaxMetaspaceSize=128m",
                "Ep29.java", "child").redirectErrorStream(true).start();
        child.getInputStream().transferTo(System.out);
        child.waitFor();
    }
}
