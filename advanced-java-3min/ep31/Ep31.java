import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.List;

public class Ep31 {
    static long count(String kind) {
        long total = 0;
        List<GarbageCollectorMXBean> beans =
                ManagementFactory.getGarbageCollectorMXBeans();
        for (GarbageCollectorMXBean bean : beans) {
            if (bean.getName().contains(kind)) {
                total += bean.getCollectionCount();
            }
        }
        return total;
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("child")) {
            long young0 = count("Young");
            long old0 = count("Old");
            long sink = 0;
            for (int i = 0; i < 3_000_000; i++) {
                byte[] b = new byte[64];
                sink += System.identityHashCode(b);
            }
            System.out.println("short-lived run: young GCs "
                    + (count("Young") - young0) + ", old GCs "
                    + (count("Old") - old0) + ", sink " + (sink & 1));
            return;
        }
        String java = System.getProperty("java.home") + "/bin/java";
        Process child = new ProcessBuilder(java, "-Xmx128m",
                "Ep31.java", "child").redirectErrorStream(true).start();
        child.getInputStream().transferTo(System.out);
        child.waitFor();
        System.out.println("most objects die in eden; promotion is the exception");
    }
}
