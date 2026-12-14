package io.learning.jvmai.ep05;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Keeps the first chunk with a given normalised text.
 *
 * <p>Boilerplate is the common case: a footer repeated on every section becomes
 * four vectors that are nearly identical, so a top three fills with the same
 * sentence. Hashing the text before indexing costs one map and removes the
 * whole class of duplicate.
 */
public final class Deduper {

    private Deduper() {
    }

    public static List<Chunk> distinct(List<Chunk> chunks) {
        Map<String, Chunk> seen = new LinkedHashMap<>();
        for (Chunk chunk : chunks) {
            seen.putIfAbsent(normalise(chunk.text()), chunk);
        }
        return new ArrayList<>(seen.values());
    }

    /** Case, whitespace and punctuation are not content. */
    static String normalise(String text) {
        return text.toLowerCase().replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").strip();
    }
}
