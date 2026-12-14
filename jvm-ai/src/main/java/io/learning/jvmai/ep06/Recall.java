package io.learning.jvmai.ep06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * recall@k, and nothing else.
 *
 * <p>Recall answers one question: was the document that holds the answer inside
 * the first k results. It does not care how good the prose looks, so it can be
 * measured on every commit and it fails for a reason you can point at.
 */
public final class Recall {

    public interface Scorer {
        double score(String query, String document);
    }

    public record Report(double at1, double at3, List<String> misses) {
    }

    private Recall() {
    }

    public static Report evaluate(Scorer scorer, List<Golden.Question> questions, List<Golden.Doc> docs) {
        int hit1 = 0;
        int hit3 = 0;
        List<String> misses = new ArrayList<>();

        for (Golden.Question question : questions) {
            List<Golden.Doc> ranked = docs.stream()
                    .sorted(Comparator.comparingDouble(
                            (Golden.Doc doc) -> -scorer.score(question.text(), doc.text())))
                    .toList();
            int position = -1;
            for (int i = 0; i < ranked.size(); i++) {
                if (ranked.get(i).id().equals(question.expected())) {
                    position = i;
                    break;
                }
            }
            if (position == 0) {
                hit1++;
            }
            if (position >= 0 && position < 3) {
                hit3++;
            } else {
                misses.add(question.expected() + " <- " + question.text());
            }
        }

        double n = questions.size();
        return new Report(hit1 / n, hit3 / n, misses);
    }
}
