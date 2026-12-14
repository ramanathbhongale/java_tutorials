package io.learning.jvmai.ep06;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * The baseline every retrieval system should beat: count shared words.
 *
 * <p>It is cheap, it needs no model, and it is unbeatable when the question
 * uses the same words as the answer. It collapses the moment the question says
 * "send something back" instead of "refund".
 */
public final class Keyword implements Recall.Scorer {

    private static final Set<String> STOP = Set.of(
            "the", "a", "an", "is", "are", "was", "were", "do", "does", "did", "my", "i",
            "to", "of", "for", "and", "or", "in", "on", "at", "it", "this", "that", "can",
            "how", "when", "what", "which", "will", "have", "has", "be", "with", "after");

    @Override
    public double score(String query, String document) {
        Set<String> asked = words(query);
        if (asked.isEmpty()) {
            return 0;
        }
        Set<String> offered = words(document);
        int shared = 0;
        for (String word : asked) {
            if (offered.contains(word)) {
                shared++;
            }
        }
        return (double) shared / asked.size();
    }

    private static Set<String> words(String text) {
        Set<String> out = new HashSet<>();
        for (String raw : text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+")) {
            if (!raw.isBlank() && !STOP.contains(raw)) {
                out.add(raw);
            }
        }
        return out;
    }
}
