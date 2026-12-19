import java.io.*;
import java.util.*;
import java.nio.file.*;

public class Ep56 {
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--child")) {
            long s = 0;
            for (long i = 0; i < 200_000_000L; i++) s += i;
            System.out.println("child sum " + s);
            return;
        }
        String java = ProcessHandle.current().info().command().orElse("java");
        Path self = Path.of("Ep56.java").toAbsolutePath();
        Process p = new ProcessBuilder(java, "-Xlog:safepoint", self.toString(), "--child")
                .redirectErrorStream(true).start();
        List<String> lines = new BufferedReader(
                new InputStreamReader(p.getInputStream())).lines().toList();
        p.waitFor();
        long pauses = lines.stream().filter(l -> l.contains("Safepoint")).count();
        System.out.println("safepoint log lines: " + pauses);
        lines.stream().filter(l -> l.contains("Safepoint")).limit(2)
                .forEach(l -> System.out.println("  " + l.substring(0, Math.min(100, l.length()))));
        System.out.println("safepoints are polls at loop back-edges and calls");
    }
}
