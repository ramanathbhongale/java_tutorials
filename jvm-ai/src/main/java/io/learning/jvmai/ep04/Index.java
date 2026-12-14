package io.learning.jvmai.ep04;

import java.util.ArrayList;
import java.util.List;

/**
 * A flat in-memory index that refuses the two things that fail silently.
 *
 * <p>First, a vector from a different model: the dimensions do not match and a
 * dot product would read the wrong slots. Second, a vector that is not unit
 * length: cosine then rewards long documents and looks like better relevance.
 */
public final class Index {

    public record Hit(String id, double score) {
    }

    private final int dimensions;
    private final List<String> ids = new ArrayList<>();
    private final List<double[]> vectors = new ArrayList<>();

    public Index(int dimensions) {
        this.dimensions = dimensions;
    }

    public void add(String id, double[] vector) {
        if (vector.length != dimensions) {
            throw new IllegalArgumentException(
                    "dimension mismatch: index is " + dimensions + ", vector is " + vector.length);
        }
        double length = Vector.norm(vector);
        if (Math.abs(length - 1) > 1e-9) {
            throw new IllegalArgumentException(
                    "vector " + id + " has length " + length + ", normalise it first");
        }
        ids.add(id);
        vectors.add(vector);
    }

    public Hit nearest(double[] query) {
        if (query.length != dimensions) {
            throw new IllegalArgumentException(
                    "dimension mismatch: index is " + dimensions + ", query is " + query.length);
        }
        Hit best = null;
        for (int i = 0; i < vectors.size(); i++) {
            double score = Vector.cosine(query, vectors.get(i));
            if (best == null || score > best.score()) {
                best = new Hit(ids.get(i), score);
            }
        }
        if (best == null) {
            throw new IllegalStateException("index is empty");
        }
        return best;
    }

    /** The same index, now asked for a ranked list instead of one winner. */
    public List<Hit> topK(double[] query, int k) {
        if (query.length != dimensions) {
            throw new IllegalArgumentException(
                    "dimension mismatch: index is " + dimensions + ", query is " + query.length);
        }
        List<Hit> hits = new ArrayList<>();
        for (int i = 0; i < vectors.size(); i++) {
            hits.add(new Hit(ids.get(i), Vector.cosine(query, vectors.get(i))));
        }
        hits.sort((a, b) -> Double.compare(b.score(), a.score()));
        return hits.subList(0, Math.min(k, hits.size()));
    }

    public int size() {
        return ids.size();
    }
}
