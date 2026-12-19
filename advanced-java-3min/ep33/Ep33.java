import java.util.ArrayList;
import java.util.List;

public class Ep33 {
    static volatile long sink;

    static void churn() {
        List<byte[]> keep = new ArrayList<>();
        for (int i = 0; i < 600; i++) {
            byte[] b = new byte[1_000_000];
            sink += System.identityHashCode(b);
            if (i % 6 == 0) keep.add(b);
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("child")) {
            churn();
            return;
        }
        String java = System.getProperty("java.home") + "/bin/java";
        for (String[] cfg : new String[][] {
                {"G1", "-XX:+UseG1GC"}, {"ZGC", "-XX:+UseZGC"}}) {
            Process p = new ProcessBuilder(java, "-Xmx256m", cfg[1],
                    "-Xlog:gc*", "Ep33.java", "child")
                    .redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes());
            p.waitFor();
            int pauses = 0;
            double total = 0;
            double max = 0;
            for (String line : out.split("\\R")) {
                if (line.contains("Pause ") && line.endsWith("ms")) {
                    String token = line.substring(line.lastIndexOf(' ') + 1);
                    double d = Double.parseDouble(
                            token.substring(0, token.length() - 2)
                                    .replace(',', '.'));
                    total += d;
                    max = Math.max(max, d);
                    pauses++;
                }
            }
            System.out.printf("%s: %d pauses, %.2f ms total, %.2f ms max%n",
                    cfg[0], pauses, total, max);
        }
    }
}
