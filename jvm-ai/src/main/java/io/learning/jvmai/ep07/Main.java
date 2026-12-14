package io.learning.jvmai.ep07;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * One command against a real Postgres with pgvector.
 *
 * <p>Run: {@code java -cp ... io.learning.jvmai.ep07.Main}. It reads
 * {@code PGVECTOR_URL}, defaulting to a local database on port 5433, drops the
 * demo table, and measures the two things a separate vector store hides: rows
 * committed without vectors, and what the index costs in recall.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        String url = System.getenv().getOrDefault(
                "PGVECTOR_URL", "jdbc:postgresql://127.0.0.1:5433/ragdemo");
        int rows = 20000;

        try (Connection c = Pg.connect(url)) {
            System.out.println("postgres: " + c.getMetaData().getDatabaseProductVersion());

            Pg.schema(c);
            Pg.loadRows(c, rows);
            System.out.printf("rows %d | unembedded %d%n", rows, Pg.unembedded(c));

            try {
                Pg.backfillBatchByBatch(c, 3);
            } catch (SQLException e) {
                System.out.println("backfill stopped: " + e.getMessage());
            }
            long drift = Pg.unembedded(c);
            System.out.printf("drift after failure: %d of %d rows%n", drift, rows);
            if (drift == 0) {
                throw new IllegalStateException("the failed backfill left no drift, demo is wrong");
            }

            long repaired = Pg.backfillOneTransaction(c);
            long after = Pg.unembedded(c);
            System.out.printf("one transaction repaired %d rows | drift %d%n", repaired, after);
            if (after != 0) {
                throw new IllegalStateException("drift survived the repair: " + after);
            }

            long t0 = System.nanoTime();
            Pg.index(c);
            System.out.printf("hnsw build: %.1f s%n", (System.nanoTime() - t0) / 1e9);
            var answerKey = Bench.exact(c, 100, 10);
            for (int build = 1; build <= 3; build++) {
                if (build > 1) {
                    Pg.index(c);
                }
                System.out.printf("build %d | recall@10 at ef 40: %.2f%n",
                        build, Bench.recallAt(c, answerKey, 10, 40));
            }

            Bench.Sweep sweep = Bench.sweep(c, 100, 10);
            System.out.printf("exact scan p50 %.2f ms%n", sweep.exactP50Millis());
            for (Bench.Run run : sweep.runs()) {
                System.out.printf("hnsw ef_search %3d | recall@10 %.2f | p50 %.2f ms%n",
                        run.efSearch(), run.recallAt10(), run.p50Millis());
            }

            List<Long> hybrid = Bench.hybrid(c, "refund parcel overseas", Pg.embeddingOf(0), 5);
            System.out.println("hybrid top5 ids: " + hybrid);
        }
    }
}
