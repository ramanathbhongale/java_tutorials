package io.learning.jvmai.ep04;

/**
 * Self-check for episode 4. Runs with assertions on:
 * {@code java -ea -cp target/classes io.learning.jvmai.ep04.Main}
 *
 * <p>Everything here is arithmetic, so it runs offline. The embedder is a real
 * trigram model, not a table of fixed vectors, which is what lets the ranking
 * failures show up instead of being asserted by hand.
 */
public final class Main {

    private static final String[] DOCS = {
            "refunds are issued within fourteen days of the return scan",
            "refund policy",
            "shipping takes two days. shipping is tracked. shipping refunds are rare. "
                    + "shipping refunds are reviewed. shipping refunds need a receipt. "
                    + "shipping refunds take longer. shipping refunds are checked by hand. "
                    + "shipping refunds are not instant. shipping refunds are not automatic",
    };

    public static void main(String[] args) {
        HashingEmbedder embedder = new HashingEmbedder();
        double[] query = embedder.embed("how long does a refund take");

        repetitionOutranksTheAnswer(embedder, query);
        rawDotProductRewardsLength(embedder, query);
        wrongModelIsRejected(embedder, query);
        unnormalisedVectorIsRejected(embedder);

        System.out.println("ep04 self-check passed");
    }

    /** The correct answer is doc0. The long document wins on repeated words. */
    private static void repetitionOutranksTheAnswer(HashingEmbedder embedder, double[] query) {
        Index index = new Index(embedder.dimensions());
        for (int i = 0; i < DOCS.length; i++) {
            index.add("doc" + i, embedder.embed(DOCS[i]));
        }
        Index.Hit hit = index.nearest(query);
        assert hit.id().equals("doc2") : "expected the repetitious document, got " + hit;
        assert hit.score() > 0.35 : hit;
        assert Vector.cosine(embedder.embed(DOCS[0]), query) > 0.2 : "doc0 must be plausibly related";
    }

    /** Before normalising, the inner product is mostly a length meter. */
    private static void rawDotProductRewardsLength(HashingEmbedder embedder, double[] query) {
        double shortRaw = Vector.dot(embedder.raw(DOCS[1]), query);
        double longRaw = Vector.dot(embedder.raw(DOCS[2]), query);
        assert longRaw > shortRaw * 5 : "length must dominate the raw dot product, got "
                + longRaw + " against " + shortRaw;
    }

    private static void wrongModelIsRejected(HashingEmbedder embedder, double[] query) {
        Index index = new Index(embedder.dimensions());
        index.add("doc0", embedder.embed(DOCS[0]));
        try {
            index.nearest(new double[384]);
            throw new AssertionError("a 384-dimension query must not be scored");
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("index is 256") : expected.getMessage();
        }
    }

    private static void unnormalisedVectorIsRejected(HashingEmbedder embedder) {
        Index index = new Index(embedder.dimensions());
        double[] raw = new double[embedder.dimensions()];
        raw[0] = 3;
        try {
            index.add("doc0", raw);
            throw new AssertionError("a vector of length 3 must not be stored");
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("normalise") : expected.getMessage();
        }
        assert Math.abs(Vector.norm(Vector.unit(raw)) - 1) < 1e-9;
    }
}
