package io.learning.traffic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Wait-time samples. Percentiles matter more than the average: tail waits are the complaint. */
public final class Metrics {

    private final List<Double> vehicleWaits = new ArrayList<>();
    private final List<Double> pedestrianWaits = new ArrayList<>();

    public void vehicleServed(double waitSeconds) {
        vehicleWaits.add(waitSeconds);
    }

    public void pedestrianServed(double waitSeconds) {
        pedestrianWaits.add(waitSeconds);
    }

    public int vehiclesServed() {
        return vehicleWaits.size();
    }

    public int pedestriansServed() {
        return pedestrianWaits.size();
    }

    public double averageVehicleWait() {
        return average(vehicleWaits);
    }

    public double p95VehicleWait() {
        return percentile(vehicleWaits, 0.95);
    }

    public double maxVehicleWait() {
        return vehicleWaits.isEmpty()
                ? 0
                : Collections.max(vehicleWaits);
    }

    public double averagePedestrianWait() {
        return average(pedestrianWaits);
    }

    public double maxPedestrianWait() {
        return pedestrianWaits.isEmpty()
                ? 0
                : Collections.max(pedestrianWaits);
    }

    private static double average(List<Double> xs) {
        return xs.isEmpty()
                ? 0
                : xs.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }

    static double percentile(List<Double> xs, double p) {
        if (xs.isEmpty()) {
            return 0;
        }
        List<Double> sorted = new ArrayList<>(xs);
        Collections.sort(sorted);
        int index = (int) Math.ceil(p * sorted.size()) - 1;
        return sorted.get(Math.max(0, Math.min(sorted.size() - 1, index)));
    }
}
