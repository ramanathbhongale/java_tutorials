import jdk.jfr.Recording;
import jdk.jfr.consumer.RecordingFile;
import java.nio.file.*;
import java.util.*;

public class Ep53 {
    public static void main(String[] args) throws Exception {
        Path file = Files.createTempFile("ep53-", ".jfr");
        Files.deleteIfExists(file);
        try (Recording r = new Recording()) {
            r.enable("jdk.CPULoad").withPeriod(java.time.Duration.ofMillis(50));
            r.enable("jdk.ThreadSleep");
            r.start();
            Thread.sleep(300);
            long s = 0;
            for (int i = 0; i < 20_000_000; i++) s += i;
            Thread.sleep(300);
            r.stop();
            r.dump(file);
            List<String> events = new ArrayList<>();
            RecordingFile.readAllEvents(file).forEach(e -> events.add(e.getEventType().getName()));
            System.out.println("recording bytes: " + Files.size(file));
            System.out.println("events recorded: " + events.size());
            System.out.println("event types: " + new TreeSet<>(events));
            if (s == 42) System.out.println(s);
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
