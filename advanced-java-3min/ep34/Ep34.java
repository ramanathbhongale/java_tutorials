import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

public class Ep34 {
    static void direct() {
        List<ByteBuffer> keep = new ArrayList<>();
        try {
            while (true) keep.add(ByteBuffer.allocateDirect(1 << 20));
        } catch (OutOfMemoryError e) {
            System.out.println("caught: " + e.getClass().getSimpleName()
                    + ": " + e.getMessage());
        }
    }

    static void heap() {
        List<byte[]> keep = new ArrayList<>();
        try {
            while (true) keep.add(new byte[1 << 20]);
        } catch (OutOfMemoryError e) {
            System.out.println("caught: " + e.getClass().getSimpleName()
                    + ": " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("child")) {
            direct();
            heap();
            return;
        }
        System.out.println("kinds: Java heap space, Metaspace, Direct buffer");
        System.out.println("memory, native thread, GC overhead limit");
        String java = System.getProperty("java.home") + "/bin/java";
        Process child = new ProcessBuilder(java, "-Xmx64m",
                "-XX:MaxDirectMemorySize=16m", "Ep34.java", "child")
                .redirectErrorStream(true).start();
        child.getInputStream().transferTo(System.out);
        child.waitFor();
    }
}
