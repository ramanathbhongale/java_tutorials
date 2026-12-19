import java.io.*;
import java.lang.management.ManagementFactory;
import java.util.*;

public class Ep54 {
    public static void main(String[] args) throws Exception {
        long pid = ProcessHandle.current().pid();
        for (String cmd : List.of("VM.version", "GC.heap_info", "Thread.print")) {
            Process p = new ProcessBuilder("jcmd", String.valueOf(pid), cmd)
                    .redirectErrorStream(true).start();
            List<String> lines = new BufferedReader(
                    new InputStreamReader(p.getInputStream())).lines().toList();
            p.waitFor();
            System.out.println(cmd + ": " + lines.size() + " lines");
            if (!lines.isEmpty()) System.out.println("  " + lines.get(0).trim());
        }
    }
}
