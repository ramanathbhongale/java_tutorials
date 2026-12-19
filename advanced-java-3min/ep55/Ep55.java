import com.sun.management.HotSpotDiagnosticMXBean;
import java.lang.management.ManagementFactory;
import java.nio.file.*;

public class Ep55 {
    static byte[] retained = new byte[4 * 1024 * 1024];

    public static void main(String[] args) throws Exception {
        Path dump = Files.createTempFile("ep55-", ".hprof");
        Files.deleteIfExists(dump);
        HotSpotDiagnosticMXBean vm = ManagementFactory.getPlatformMXBean(
                HotSpotDiagnosticMXBean.class);
        vm.dumpHeap(dump.toString(), true);
        long bytes = Files.size(dump);
        System.out.println("heap dump: " + bytes / (1024 * 1024) + " MB");
        System.out.println("live objects only: true");
        System.out.println("retained array bytes: " + retained.length);
        Files.deleteIfExists(dump);
        System.out.println("next: dominator tree -> biggest retained size");
    }
}
