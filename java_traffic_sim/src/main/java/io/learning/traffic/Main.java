package io.learning.traffic;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

/**
 * Runs one scenario, optionally dumps a frame every tick and prints the metrics.
 *
 *   java ... Main fixed                    frames in out/frames-fixed
 *   java ... Main adaptive -s 1800 noframes
 *   java ... Main adaptive -s 60 --clock real
 */
public final class Main {

    private static final double SECONDS = 60;

    public static void main(String[] args) throws IOException {
        String which = args.length > 0 && !args[0].startsWith("-")
                ? args[0].toLowerCase(Locale.ROOT)
                : "adaptive";
        if (which.equals("corridor")) {
            corridor(args);
            return;
        }
        if (which.equals("learn")) {
            learn(args);
            return;
        }
        Policy policy = switch (which) {
            case "fixed", "fixedpolicy" -> new FixedPolicy();
            case "fair", "fairpolicy" -> new FairPolicy();
            default -> new AdaptivePolicy();
        };

        double seconds = SECONDS;
        String csvPath = null;
        long seed = 42;
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equals("-s")) {
                seconds = Double.parseDouble(args[i + 1]);
            }
            if (args[i].equals("--csv")) {
                csvPath = args[i + 1];
            }
            if (args[i].equals("--seed")) {
                seed = Long.parseLong(args[i + 1]);
            }
            if (args[i].equals("--walker-weight")) {
                policy = new FairPolicy(26, 4, 18,
                        Double.parseDouble(args[i + 1]));
            }
        }
        boolean withFrames = !Arrays.asList(args).contains("noframes");
        Clock clock = Arrays.asList(args).contains("real")
                ? Clock.real()
                : Clock.virtual();

        Simulator simulator = new Simulator(clock, seed, policy);
        RoadView view = new RoadView();

        Path frames = Path.of("out", "frames-" + policy.name());
        if (withFrames) {
            Files.createDirectories(frames);
        }

        long wallStart = System.nanoTime();
        int frame = 0;
        try (var csv = csvPath == null ? null
                : Files.newBufferedWriter(Path.of(csvPath))) {
            if (csv != null) {
                csv.write("t,phase,walkers,total,served\n");
            }
            for (double end = seconds; simulator.now() < end; ) {
                simulator.step();
                frame++;
                if (withFrames) {
                    view.save(simulator, frames.resolve(
                            String.format(Locale.ROOT, "f%05d.png", frame)));
                }
                if (csv != null) {
                    csv.write(String.format(Locale.ROOT,
                            "%.2f,%d,%d,%d,%d%n",
                            simulator.now(),
                            Phase.CYCLE.indexOf(simulator.phase()),
                            simulator.pedestriansWaiting(),
                            simulator.totalWaiting(),
                            simulator.metrics().vehiclesServed()));
                }
            }
        }
        double wallSeconds = (System.nanoTime() - wallStart) / 1e9;

        Metrics m = simulator.metrics();
        System.out.printf(Locale.ROOT, """
                policy      %s
                clock       %s
                simulated   %.0f s
                wall        %.2f s (%.0fx real time)
                frames      %d
                served      %d vehicles, %d pedestrians
                avg wait    %.1f s
                p95 wait    %.1f s
                max wait    %.1f s
                peds avg    %.1f s
                digest      %016x
                """,
                policy.name(), clock.name(), seconds, wallSeconds,
                wallSeconds > 0 ? seconds / wallSeconds : 0, frame,
                m.vehiclesServed(), m.pedestriansServed(),
                m.averageVehicleWait(), m.p95VehicleWait(),
                m.maxVehicleWait(), m.averagePedestrianWait(),
                simulator.digest());

        if (withFrames) {
            Files.writeString(frames.resolve("metrics.txt"),
                    String.format(Locale.ROOT,
                            "policy=%s served=%d avg=%.2f p95=%.2f max=%.2f digest=%016x%n",
                            policy.name(), m.vehiclesServed(),
                            m.averageVehicleWait(), m.p95VehicleWait(),
                            m.maxVehicleWait(), simulator.digest()));
        }
    }

    /** Three junctions, one offset, one platoon survival number. */
    private static void corridor(String[] args) {
        String which = "fixed";
        double seconds = 1800;
        double offset = 0;
        double travel = Corridor.TRAVEL;
        long seed = 42;
        for (int i = 1; i < args.length - 1; i++) {
            String value = args[i + 1];
            switch (args[i]) {
                case "-s" -> seconds = Double.parseDouble(value);
                case "--offset" -> offset = Double.parseDouble(value);
                case "--travel" -> travel = Double.parseDouble(value);
                case "--seed" -> seed = Long.parseLong(value);
                case "--policy" -> which = value.toLowerCase(Locale.ROOT);
                default -> {
                }
            }
        }
        Policy policy = switch (which) {
            case "adaptive" -> new AdaptivePolicy();
            case "fair" -> new FairPolicy();
            default -> new FixedPolicy();
        };

        Corridor corridor = new Corridor(seed, policy, offset, travel);
        corridor.run(seconds);
        Metrics m = corridor.arterial();
        System.out.printf(Locale.ROOT, """
                corridor    offset %.0f s, travel %.0f s
                policy      %s
                simulated   %.0f s
                complete    %d through vehicles
                clean       %d whole trip (%d left junction one)
                survival    %.1f%% of the platoon
                stops       %.2f per vehicle
                arterial avg %.1f s, p95 %.1f s, max %.1f s
                """,
                offset, travel, policy.name(), seconds,
                corridor.completePasses(), corridor.cleanPasses(),
                corridor.cleanFirst(), 100 * corridor.survival(),
                corridor.averageStops(), m.averageVehicleWait(),
                m.p95VehicleWait(), m.maxVehicleWait());
    }

    /** Train a table, then run it on the demand it learned and on a demand it did not. */
    private static void learn(String[] args) {
        double seconds = 1800;
        double trainSeconds = 900;
        double trainDemand = 0.55;
        double shift = 1.5;
        long seed = 17;
        long evalSeed = 42;
        for (int i = 1; i < args.length - 1; i++) {
            String value = args[i + 1];
            switch (args[i]) {
                case "-s" -> seconds = Double.parseDouble(value);
                case "--train-seconds" -> trainSeconds = Double.parseDouble(value);
                case "--train-demand" -> trainDemand = Double.parseDouble(value);
                case "--shift" -> shift = Double.parseDouble(value);
                case "--seed" -> seed = Long.parseLong(value);
                case "--eval-seed" -> evalSeed = Long.parseLong(value);
                default -> {
                }
            }
        }

        long started = System.nanoTime();
        long[] trainSeeds = {seed, seed + 6, seed + 12};
        Map<Double, TablePolicy> learned = new LinkedHashMap<>();
        for (double weight : new double[]{0.1, 1.0}) {
            learned.put(weight, Trainer.train(trainSeeds, trainDemand,
                    trainSeconds, weight));
        }
        double trainWall = (System.nanoTime() - started) / 1e9;
        System.out.printf(Locale.ROOT, """
                trained     %.0f s each, demand %.2f, seeds %d/%d/%d, wall %.1f s
                """, trainSeconds, trainDemand, seed, seed + 6, seed + 12,
                trainWall);
        for (Map.Entry<Double, TablePolicy> entry : learned.entrySet()) {
            System.out.printf(Locale.ROOT,
                    "  table walker-weight %.1f: %d states, fallback %.0f s%n",
                    entry.getKey(), entry.getValue().table().size(),
                    entry.getValue().fallback());
        }

        for (double demand : new double[]{trainDemand, trainDemand * shift}) {
            System.out.printf(Locale.ROOT, "%neval demand %.2f, seed %d%n",
                    demand, evalSeed);
            System.out.printf(Locale.ROOT, "  %-10s %6s %6s %6s %8s%n",
                    "policy", "avg", "p95", "peds", "unseen");
            List<Policy> policies = new ArrayList<>(List.of(new FixedPolicy(),
                    new AdaptivePolicy(), new FairPolicy()));
            policies.addAll(learned.values());
            for (Policy policy : policies) {
                if (policy instanceof TablePolicy table) {
                    table.resetCounters();
                }
                Simulator sim = new Simulator(Clock.virtual(), evalSeed, policy,
                        java.util.Set.of(), demand);
                sim.run(seconds);
                Metrics m = sim.metrics();
                String unseen = policy instanceof TablePolicy table
                        ? String.format(Locale.ROOT, "%5.1f%%",
                        100 * table.unseenShare())
                        : "-";
                String label = policy.name();
                for (Map.Entry<Double, TablePolicy> entry : learned.entrySet()) {
                    if (entry.getValue() == policy) {
                        label = String.format(Locale.ROOT, "learned %.1f",
                                entry.getKey());
                    }
                }
                System.out.printf(Locale.ROOT,
                        "  %-10s %6.1f %6.1f %6.1f %8s%n",
                        label, m.averageVehicleWait(), m.p95VehicleWait(),
                        m.averagePedestrianWait(), unseen);
            }
        }

        TablePolicy first = learned.values().iterator().next();
        System.out.println();
        for (Phase phase : Phase.CYCLE) {
            StringBuilder row = new StringBuilder(
                    String.format(Locale.ROOT, "  %-12s", phase.id()));
            for (int bucket = 0; bucket < TablePolicy.buckets(); bucket++) {
                Double seconds2 = first.table().get(
                        new TablePolicy.Key(phase, bucket));
                row.append(String.format(Locale.ROOT, " %5s",
                        seconds2 == null ? "-" : String.format(Locale.ROOT,
                                "%.0f", seconds2)));
            }
            System.out.println(row);
        }
    }
}
