package io.learning.jvmai.ep04;

/**
 * A real embedder with no model file: character trigrams hashed into 256 slots.
 *
 * <p>It is deterministic, it is L2 normalised, and it is bad in the way every
 * small bag-of-words model is bad. That is enough to demonstrate the two
 * failures this episode is about, which are arithmetic and not inference.
 * Replace it with a hosted or ONNX model and the index contract does not move.
 */
public final class HashingEmbedder implements Embedder {

    public static final int DIMENSIONS = 256;

    @Override
    public int dimensions() {
        return DIMENSIONS;
    }

    @Override
    public double[] embed(String text) {
        return Vector.unit(raw(text));
    }

    /** Counts before normalising. What a dot-product index would have stored. */
    public double[] raw(String text) {
        double[] raw = new double[DIMENSIONS];
        String padded = "  " + text.toLowerCase().replaceAll("[^a-z0-9 ]", " ") + "  ";

        for (String word : padded.split("\\s+")) {
            if (word.isBlank()) {
                continue;
            }
            String marked = " " + word + " ";
            for (int i = 0; i + 3 <= marked.length(); i++) {
                raw[slot(marked.substring(i, i + 3))] += 1;
            }
        }
        return raw;
    }

    /** FNV-1a, then a mask. Stable across JVMs, which String.hashCode is not guaranteed to be. */
    private static int slot(String trigram) {
        int hash = 0x811c9dc5;
        for (int i = 0; i < trigram.length(); i++) {
            hash ^= trigram.charAt(i);
            hash *= 0x01000193;
        }
        return (hash & 0x7fffffff) % DIMENSIONS;
    }
}
