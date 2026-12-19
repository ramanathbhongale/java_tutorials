import java.lang.management.*;
import com.sun.management.HotSpotDiagnosticMXBean;

public class Ep52 {
    public static void main(String[] args) {
        HotSpotDiagnosticMXBean vm = ManagementFactory.getPlatformMXBean(
                HotSpotDiagnosticMXBean.class);
        String compressed = vm.getVMOption("UseCompressedOops").getValue();
        String classPointers = vm.getVMOption("UseCompressedClassPointers").getValue();
        long max = Runtime.getRuntime().maxMemory();
        System.out.println("UseCompressedOops: " + compressed);
        System.out.println("UseCompressedClassPointers: " + classPointers);
        System.out.println("heap max MB: " + max / (1024 * 1024));
        System.out.println("reference size: 4 bytes instead of 8");
    }
}
