package io.learning.jvmai.ep06;

import io.learning.jvmai.ep04.Embedder;
import io.learning.jvmai.ep04.HashingEmbedder;
import io.learning.jvmai.ep04.Vector;

import java.util.List;

/**
 * Self-check for episode 6. Runs offline with assertions on:
 * {@code java -ea -cp target/classes io.learning.jvmai.ep06.Main}
 *
 * <p>Offline it checks the arithmetic of recall@k on a fixture, which is the
 * part that silently flatters a team. With {@code --live} it embeds the golden
 * set through Ollama and prints the real numbers.
 */
public final class Main {

    public static void main(String[] args) {
        evaluatorCountsPositions();
        keywordScoresSharedWords();
        System.out.println("ep06 self-check passed");
        if (args.length > 0 && args[0].equals("--live")) {
            measure();
        }
    }

    private static void evaluatorCountsPositions() {
        List<Golden.Doc> docs = List.of(
                new Golden.Doc("win", "x"),
                new Golden.Doc("second", "y"),
                new Golden.Doc("third", "z"));
        List<Golden.Question> questions = List.of(
                new Golden.Question("win", "win"),
                new Golden.Question("second", "second"),
                new Golden.Question("missing", "win"));

        Recall.Report report = Recall.evaluate(
                (query, document) -> document.equals(query) ? 1 : 0, questions, docs);

        assert report.at1() == 2.0 / 3 : report.at1();
        assert report.at3() == 1.0 : report.at3();
        assert report.misses().isEmpty() : report.misses();
    }

    private static void keywordScoresSharedWords() {
        Keyword keyword = new Keyword();
        assert keyword.score("refunds days", "refunds are issued within fourteen days") == 1;
        assert keyword.score("refund policy", "refunds are issued within fourteen days") == 0
                : "no stemming: refund does not match refunds";
        assert keyword.score("parcel overseas", "domestic shipping takes two days") == 0;
        assert keyword.score("the a an", "refunds are issued") == 0 : "stop words must score zero";
    }

    private static void measure() {
        List<Golden.Doc> docs = Golden.DOCS;
        List<Golden.Question> questions = Golden.QUESTIONS;

        Recall.Report keyword = Recall.evaluate(new Keyword(), questions, docs);
        System.out.printf("keyword     recall@1 %.2f  recall@3 %.2f%n", keyword.at1(), keyword.at3());

        Embedder embedder = new OllamaEmbedder("all-minilm");
        double[][] docVectors = new double[docs.size()][];
        for (int i = 0; i < docs.size(); i++) {
            docVectors[i] = embedder.embed(docs.get(i).text());
        }
        Recall.Report embedded = Recall.evaluate((query, document) -> {
            int index = docs.stream().map(Golden.Doc::text).toList().indexOf(document);
            return Vector.cosine(embedder.embed(query), docVectors[index]);
        }, questions, docs);

        System.out.printf("embeddings  recall@1 %.2f  recall@3 %.2f  dims %d%n",
                embedded.at1(), embedded.at3(), embedder.dimensions());
        for (String miss : embedded.misses()) {
            System.out.println("  miss: " + miss);
        }
        for (String miss : keyword.misses()) {
            System.out.println("  keyword miss: " + miss);
        }
        assert new HashingEmbedder().dimensions() == 256;
    }
}
