package io.learning.jvmai.ep04;

/**
 * Two vectors in, one number out.
 *
 * <p>Cosine ignores magnitude on purpose: it answers "same direction", not
 * "same size". That is only true if both vectors are unit length, so the check
 * lives here rather than in a comment.
 */
public final class Vector {

    private Vector() {
    }

    public static double norm(double[] v) {
        double sum = 0;
        for (double x : v) {
            sum += x * x;
        }
        return Math.sqrt(sum);
    }

    /** The vector divided by its length, so every stored vector is comparable. */
    public static double[] unit(double[] v) {
        double length = norm(v);
        if (length == 0) {
            throw new IllegalArgumentException("cannot normalise a zero vector");
        }
        double[] out = new double[v.length];
        for (int i = 0; i < v.length; i++) {
            out[i] = v[i] / length;
        }
        return out;
    }

    /** The raw inner product. Grows with the length of both vectors. */
    public static double dot(double[] a, double[] b) {
        if (a.length != b.length) {
            throw new IllegalArgumentException(
                    "dimension mismatch: " + a.length + " against " + b.length);
        }
        double sum = 0;
        for (int i = 0; i < a.length; i++) {
            sum += a[i] * b[i];
        }
        return sum;
    }

    /** Dot product with both lengths divided out: the safe metric for mixed-length text. */
    public static double cosine(double[] a, double[] b) {
        double denominator = norm(a) * norm(b);
        return denominator == 0 ? 0 : dot(a, b) / denominator;
    }
}
