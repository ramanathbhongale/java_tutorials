package io.learning.jvmai.ep05;

import io.learning.jvmai.ep04.HashingEmbedder;
import io.learning.jvmai.ep04.Index;
import io.learning.jvmai.ep04.Vector;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Self-check for episode 5. Runs with assertions on:
 * {@code java -ea -cp target/classes io.learning.jvmai.ep05.Main}
 *
 * <p>Reuses the embedder and the index from episode four. The failure measured
 * here is duplication, and the fix is a text hash, not a better model.
 */
public final class Main {

    private static final String DOC = """
            Refunds are issued within fourteen days of the return scan, to the original card.

            Shipping takes two business days inside the country and is tracked from the depot.

            Warranty covers manufacturing defects for two years from the invoice date.

            Questions? Contact support at help.example.com or open a ticket in the portal.
            """;

    private static final String QUERY = "how do I contact support";

    public static void main(String[] args) {
        HashingEmbedder embedder = new HashingEmbedder();
        Splitter splitter = new Splitter(140, 40);

        List<Chunk> ingested = new ArrayList<>();
        // The same page ingested three times: a retry, a mirror, a re-import.
        for (String docId : List.of("faq-a", "faq-b", "faq-c")) {
            ingested.addAll(splitter.split(docId, DOC));
        }

        double[] query = embedder.embed(QUERY);

        Index before = index(ingested, embedder);
        List<Index.Hit> beforeHits = before.topK(query, 3);
        assert beforeHits.size() == 3 : beforeHits;
        assert sameText(beforeHits, ingested) : "expected the same paragraph three times, got " + beforeHits;

        List<Chunk> clean = Deduper.distinct(ingested);
        assert clean.size() < ingested.size() : "dedupe removed nothing";

        Index after = index(clean, embedder);
        List<Index.Hit> afterHits = after.topK(query, 3);
        assert afterHits.size() == 3 : afterHits;
        assert distinctTexts(afterHits, clean) : "dedupe left duplicates: " + afterHits;

        overlapRepeatsText(splitter);

        System.out.println("ep05 self-check passed");
    }

    private static Index index(List<Chunk> chunks, HashingEmbedder embedder) {
        Index index = new Index(embedder.dimensions());
        for (Chunk chunk : chunks) {
            index.add(chunk.docId() + "#" + chunk.ordinal(), embedder.embed(chunk.text()));
        }
        return index;
    }

    private static Chunk find(List<Chunk> chunks, String id) {
        String[] parts = id.split("#");
        return chunks.stream()
                .filter(c -> c.docId().equals(parts[0]) && c.ordinal() == Integer.parseInt(parts[1]))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("no chunk " + id));
    }

    private static boolean sameText(List<Index.Hit> hits, List<Chunk> chunks) {
        Set<String> texts = new LinkedHashSet<>();
        for (Index.Hit hit : hits) {
            texts.add(Deduper.normalise(find(chunks, hit.id()).text()));
        }
        return texts.size() == 1;
    }

    private static boolean distinctTexts(List<Index.Hit> hits, List<Chunk> chunks) {
        Set<String> texts = new LinkedHashSet<>();
        for (Index.Hit hit : hits) {
            texts.add(Deduper.normalise(find(chunks, hit.id()).text()));
        }
        return texts.size() == hits.size();
    }

    /** Overlap is a second copy of the same words, and a text hash cannot see it. */
    private static void overlapRepeatsText(Splitter splitter) {
        String longDoc = "Shipping is tracked from the depot and handed to a partner for the last mile. "
                + "The partner scans the parcel at every hub and the customer sees each scan. "
                + "Claims for a lost parcel open after ten days without a scan.";
        List<Chunk> chunks = splitter.split("shipping", longDoc);
        assert chunks.size() >= 2 : "expected an overlap split, got " + chunks.size();

        String first = Deduper.normalise(chunks.get(0).text());
        String tail = first.substring(Math.max(0, first.length() - 30));
        String second = Deduper.normalise(chunks.get(1).text());
        assert second.contains(tail) : "second chunk must start with the tail of the first";
        assert Deduper.distinct(chunks).size() == chunks.size()
                : "a text hash must not collapse chunks that differ only by their neighbour";
    }
}
