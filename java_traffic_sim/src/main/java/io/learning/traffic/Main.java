package io.learning.traffic;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;

/**
 * Runs one scenario, dumps a frame every tick and prints the metrics.
 *
 *   java ... Main fixed        frames in out/frames-fixed
 *   java ... Main adaptive -s 1800 noframes
 */
public final class Main {

    private static final double SECONDS = 60;

    public static void main(String[] args) throws IOException {
        String which = args.length > 0 ? args[0].toLowerCase(Locale.ROOT) : "adaptive";
        Policy policy = which.startsWith("fixed")
                ? new FixedPolicy()
                : new AdaptivePolicy();

        double seconds = SECONDS;
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equals("-s")) {
                seconds = Double.parseDouble(args[i + 1]);
            }
        }
        boolean withFrames = !Arrays.asList(args).contains("noframes");

        Simulator simulator = new Simulator(42, policy);
        RoadView view = new RoadView();

        Path frames = Path.of("out", "frames-" + policy.name());
        if (withFrames) {
            Files.createDirectories(frames);
        }

        int frame = 0;
        for (double end = seconds; simulator.now() < end; ) {
            simulator.step();
            frame++;
            if (withFrames) {
                view.save(simulator, frames.resolve(
                        String.format(Locale.ROOT, "f%05d.png", frame)));
            }
        }

        Metrics m = simulator.metrics();
        System.out.printf(Locale.ROOT, """
                policy      %s
                simulated   %.0f s
                frames      %d
                served      %d vehicles, %d pedestrians
                avg wait    %.1f s
                p95 wait    %.1f s
                max wait    %.1f s
                peds avg    %.1f s
                """,
                policy.name(), seconds, frame,
                m.vehiclesServed(), m.pedestriansServed(),
                m.averageVehicleWait(), m.p95VehicleWait(),
                m.maxVehicleWait(), m.averagePedestrianWait());

        if (withFrames) {
            Files.writeString(frames.resolve("metrics.txt"),
                    String.format(Locale.ROOT,
                            "policy=%s served=%d avg=%.2f p95=%.2f max=%.2f%n",
                            policy.name(), m.vehiclesServed(),
                            m.averageVehicleWait(), m.p95VehicleWait(),
                            m.maxVehicleWait()));
        }
    }
}
