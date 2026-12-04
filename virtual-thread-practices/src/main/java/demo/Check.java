package demo;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Each scenario runs in its own JVM so the scheduler parallelism is fixed at
 * startup. The check fails if a pinned run is not slow, if the lock run is not
 * fast, or if the semaphore does not bound the fan-out.
 */
public final class Check {

    private Check() {
    }

    public static void main(String[] args) throws Exception {
        Map<String, String> sync = run("sync", "1");
        Map<String, String> lock = run("lock", "1");
        Map<String, String> open = run("fanout", null);
        Map<String, String> bound = run("fanout-bounded", null);

        long syncMs = Long.parseLong(sync.get("elapsed"));
        long lockMs = Long.parseLong(lock.get("elapsed"));
        int openPeak = Integer.parseInt(open.get("peak"));
        int boundPeak = Integer.parseInt(bound.get("peak"));

        if (syncMs < 1200) {
            throw new AssertionError("monitor should pin the single carrier, got " + syncMs + " ms");
        }
        if (lockMs > 800) {
            throw new AssertionError("ReentrantLock should release the carrier, got " + lockMs + " ms");
        }
        if (openPeak < 200) {
            throw new AssertionError("unbounded fan-out should flood the downstream, got " + openPeak);
        }
        if (boundPeak > 10) {
            throw new AssertionError("semaphore should cap the downstream at 10, got " + boundPeak);
        }

        System.out.printf("CHECK OK: monitor %d ms vs lock %d ms on one carrier; "
                        + "fan-out peak %d vs %d bounded%n",
                syncMs, lockMs, openPeak, boundPeak);
    }

    private static Map<String, String> run(String mode, String parallelism) throws Exception {
        Path java = Path.of(System.getProperty("java.home"), "bin", "java");
        java.util.List<String> command = new java.util.ArrayList<>();
        command.add(java.toString());
        if (parallelism != null) {
            command.add("-Djdk.virtualThreadScheduler.parallelism=" + parallelism);
        }
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add("demo.Main");
        command.add(mode);

        Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        String line = "";
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String current;
            while ((current = reader.readLine()) != null) {
                if (current.contains("=")) {
                    line = current;
                }
            }
        }
        process.waitFor();

        Map<String, String> values = new LinkedHashMap<>();
        for (String pair : line.split("\\s+")) {
            int split = pair.indexOf('=');
            if (split > 0) {
                values.put(pair.substring(0, split), pair.substring(split + 1));
            }
        }
        if (!values.containsKey("elapsed") && !values.containsKey("peak")) {
            throw new AssertionError("no measurement from mode " + mode + ": " + line);
        }
        return values;
    }
}
