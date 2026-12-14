package io.learning.jvmai.ep10;

import jdk.incubator.vector.DoubleVector;
import jdk.incubator.vector.VectorOperators;
import jdk.incubator.vector.VectorSpecies;

/**
 * The same dot product written twice: a scalar loop and the incubating Vector API.
 *
 * <p>The vector version is not faster because it is newer. It is faster when the
 * JIT picks a species the CPU has instructions for, and the loop is long enough
 * for the setup to disappear. The measurement prints the species the runtime
 * chose, so the claim is attached to the hardware it was measured on.
 */
public final class Dot {

    private static final VectorSpecies<Double> SPECIES = DoubleVector.SPECIES_PREFERRED;

    private Dot() {
    }

    public static double scalar(double[] a, double[] b) {
        double sum = 0;
        for (int i = 0; i < a.length; i++) {
            sum += a[i] * b[i];
        }
        return sum;
    }

    public static double vector(double[] a, double[] b) {
        int length = a.length;
        int i = 0;
        DoubleVector accumulator = DoubleVector.zero(SPECIES);
        for (; i < SPECIES.loopBound(length); i += SPECIES.length()) {
            DoubleVector va = DoubleVector.fromArray(SPECIES, a, i);
            DoubleVector vb = DoubleVector.fromArray(SPECIES, b, i);
            accumulator = accumulator.add(va.mul(vb));
        }
        double sum = accumulator.reduceLanes(VectorOperators.ADD);
        for (; i < length; i++) {
            sum += a[i] * b[i];
        }
        return sum;
    }

    public static String species() {
        return SPECIES.toString();
    }
}
