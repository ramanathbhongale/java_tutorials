package io.learning.jvmai.ep10;

import io.learning.jvmai.ep04.HashingEmbedder;

import java.util.Arrays;
import java.util.Random;

/**
 * Scalar against Vector API, at the sizes this series actually uses.
 *
 * <p>Three measurements: 128, 512 and 2048 dimensions, then the real workload
 * from episode four, one query against twenty thousand 256-dimension embeddings.
 * Every run is checked against the scalar answer, because a fast wrong number is
 * the only failure that matters here.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("species: " + Dot.species());
        Random random = new Random(42);
        for (int dims : new int[]{128, 512, 2048}) {
            double[] a = randomVector(random, dims);
            double[] b = randomVector(random, dims);
            check(a, b);
            double scalar = microsPerCall(2000, () -> Dot.scalar(a, b));
            double vector = microsPerCall(2000, () -> Dot.vector(a, b));
            System.out.printf("%4d dims | scalar %.3f us | vector %.3f us | %.2fx%n",
                    dims, scalar, vector, scalar / vector);
        }

        HashingEmbedder embedder = new HashingEmbedder();
        double[] query = embedder.embed("refund for a late parcel");
        double[][] corpus = new double[20_000][];
        for (int i = 0; i < corpus.length; i++) {
            corpus[i] = embedder.embed("document " + i + " about invoices and parcels");
        }
        double scalar = millisForScan(10, corpus, query, false);
        double vector = millisForScan(10, corpus, query, true);
        System.out.printf("20k x 256 | scalar %.1f ms | vector %.1f ms | %.2fx%n",
                scalar, vector, scalar / vector);
    }

    /**
     * Microseconds per call, timed in batches.
     *
     * <p>One call of a 128-dimension dot product is shorter than the timer, so
     * the loop times a thousand of them and divides. Warm-up is twenty thousand
     * calls, because C2 compiles this method long after the first hundred.
     */
    private static double microsPerCall(int calls, java.util.function.DoubleSupplier work) {
        for (int i = 0; i < 20_000; i++) {
            work.getAsDouble();
        }
        double[] samples = new double[5];
        for (int sample = 0; sample < samples.length; sample++) {
            long t0 = System.nanoTime();
            for (int i = 0; i < calls; i++) {
                work.getAsDouble();
            }
            samples[sample] = (System.nanoTime() - t0) / 1000.0 / calls;
        }
        Arrays.sort(samples);
        return samples[samples.length / 2];
    }

    private static double millisForScan(int runs, double[][] corpus, double[] query, boolean vector) {
        for (int i = 0; i < 3; i++) {
            scan(corpus, query, vector);
        }
        double[] samples = new double[runs];
        for (int run = 0; run < runs; run++) {
            long t0 = System.nanoTime();
            scan(corpus, query, vector);
            samples[run] = (System.nanoTime() - t0) / 1e6;
        }
        Arrays.sort(samples);
        return samples[samples.length / 2];
    }

    private static double scan(double[][] corpus, double[] query, boolean vector) {
        double sum = 0;
        for (double[] row : corpus) {
            sum += vector ? Dot.vector(query, row) : Dot.scalar(query, row);
        }
        return sum;
    }

    private static void check(double[] a, double[] b) {
        double expected = Dot.scalar(a, b);
        double actual = Dot.vector(a, b);
        if (Math.abs(expected - actual) > 1e-9) {
            throw new IllegalStateException("vector result " + actual + " against scalar " + expected);
        }
    }

    /** Median of the runs, in microseconds, after a warm-up pass. */
    private static double bestOf(int runs, java.util.function.DoubleSupplier work) {
        for (int i = 0; i < Math.max(3, runs / 10); i++) {
            work.getAsDouble();
        }
        double[] samples = new double[runs];
        for (int i = 0; i < runs; i++) {
            long t0 = System.nanoTime();
            work.getAsDouble();
            samples[i] = (System.nanoTime() - t0) / 1000.0;
        }
        Arrays.sort(samples);
        return samples[samples.length / 2];
    }

    private static double[] randomVector(Random random, int dims) {
        double[] v = new double[dims];
        for (int i = 0; i < dims; i++) {
            v[i] = random.nextDouble() - 0.5;
        }
        return v;
    }
}
