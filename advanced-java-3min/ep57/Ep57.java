import com.sun.management.HotSpotDiagnosticMXBean;
import java.lang.management.ManagementFactory;

public class Ep57 {
    public static void main(String[] args) {
        HotSpotDiagnosticMXBean vm = ManagementFactory.getPlatformMXBean(
                HotSpotDiagnosticMXBean.class);
        try {
            System.out.println("UseBiasedLocking: " +
                    vm.getVMOption("UseBiasedLocking").getValue());
        } catch (IllegalArgumentException e) {
            System.out.println("UseBiasedLocking: option absent on this JDK");
        }
        Object lock = new Object();
        int h = System.identityHashCode(lock);
        synchronized (lock) { }
        System.out.println("identity hash stays stable: " +
                (h == System.identityHashCode(lock)));
        System.out.println("runtime: " + Runtime.version());
        System.out.println("removed in JDK 15 by JEP 374");
    }
}
