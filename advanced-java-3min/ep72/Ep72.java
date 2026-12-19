import java.nio.ByteBuffer;
import java.time.Instant;

public class Ep72 {
    public static void main(String[] args) {
        ProcessHandle self = ProcessHandle.current();
        System.out.println("broken: JNI needs C glue and a System.loadLibrary stub");
        System.out.println("fixed:  native pid via ProcessHandle " + self.pid()
                + ", started " + self.info().startInstant().orElse(Instant.EPOCH));

        int mib = 64;
        long t0 = System.nanoTime();
        ByteBuffer direct = ByteBuffer.allocateDirect(mib << 20);
        for (int i = 0; i < (mib << 17); i++) {
            direct.putLong(i << 3, i);
        }
        long ms = (System.nanoTime() - t0) / 1_000_000;

        Runtime rt = Runtime.getRuntime();
        System.out.println("fixed:  " + mib + " MiB off-heap written in " + ms + " ms");
        System.out.println("fixed:  heap max " + (rt.maxMemory() >> 20)
                + " MiB, direct buffer lives outside it");
        System.out.println("status: FFM preview in 21 (JEP 442), final in 22 (JEP 454)");
    }
}
