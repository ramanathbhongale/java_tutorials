import java.net.URI;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class Ep70 {
    static List<String> baseClasses() throws Exception {
        FileSystem jrt = FileSystems.getFileSystem(URI.create("jrt:/"));
        List<String> names = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(jrt.getPath("/modules/java.base"))) {
            walk.filter(p -> p.toString().endsWith(".class"))
                .forEach(p -> {
                    String s = p.toString();
                    String n = s.substring(s.indexOf("/java.base/") + 11);
                    n = n.substring(0, n.length() - 6).replace('/', '.');
                    if (!n.endsWith("module-info") && !n.endsWith("package-info")) {
                        names.add(n);
                    }
                });
        }
        return names;
    }

    static int touch(List<String> names) {
        ClassLoader loader = ClassLoader.getSystemClassLoader();
        int loaded = 0;
        for (String n : names) {
            try {
                Class.forName(n, false, loader);
                loaded++;
            } catch (Throwable ignored) {
                // some classes need optional native or module support
            }
        }
        return loaded;
    }

    public static void main(String[] args) throws Exception {
        List<String> names = baseClasses();
        long t0 = System.nanoTime();
        int n1 = touch(names);
        long first = (System.nanoTime() - t0) / 1_000_000;

        t0 = System.nanoTime();
        int n2 = touch(names);
        long second = (System.nanoTime() - t0) / 1_000_000;

        Path home = Path.of(System.getProperty("java.home"));
        Path jsa = home.resolve("lib/server/classes.jsa");
        if (!Files.exists(jsa)) {
            jsa = home.resolve("bin/server/classes.jsa");
        }
        System.out.println("java.base classes listed: " + names.size());
        System.out.println("broken: first touch " + n1 + " classes, " + first + " ms of startup work");
        System.out.println("fixed:  second touch " + n2 + " classes, " + second + " ms, metadata reused");
        System.out.println("archive: classes.jsa present " + Files.exists(jsa)
                + (Files.exists(jsa) ? ", " + (Files.size(jsa) / (1024 * 1024)) + " MB mapped read-only" : ""));
    }
}
