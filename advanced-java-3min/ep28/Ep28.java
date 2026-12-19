import com.sun.management.OperatingSystemMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;

public class Ep28 {
    public static void main(String[] args) {
        Runtime rt = Runtime.getRuntime();
        long heapMax = rt.maxMemory();
        long heapUsed = rt.totalMemory() - rt.freeMemory();
        MemoryMXBean mem = ManagementFactory.getMemoryMXBean();
        long nonHeap = mem.getNonHeapMemoryUsage().getUsed();
        OperatingSystemMXBean os = (OperatingSystemMXBean)
                ManagementFactory.getOperatingSystemMXBean();
        long ram = os.getTotalMemorySize();

        System.out.printf("heap max: %d MB, machine RAM: %d MB%n",
                heapMax >> 20, ram >> 20);
        System.out.printf("heap used: %d MB, non-heap used: %d MB%n",
                heapUsed >> 20, nonHeap >> 20);
        System.out.printf("live threads: %d, each owns a stack%n",
                Thread.activeCount());
        System.out.println("heap is shared; stack and PC are per thread");
    }
}
