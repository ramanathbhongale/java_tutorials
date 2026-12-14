package io.learning.jvmai.ep07;

import io.learning.jvmai.ep04.HashingEmbedder;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Postgres as the vector store: one table, one generated column, one index.
 *
 * <p>The episode is about the failure mode a separate vector database hides:
 * rows committed without embeddings. Everything here is SQL the database can
 * check, and the backfill is either one transaction or a count of drift.
 */
public final class Pg {

    private static final HashingEmbedder EMBEDDER = new HashingEmbedder();

    private Pg() {
    }

    public static Connection connect(String url) throws SQLException {
        return DriverManager.getConnection(url, "postgres", "");
    }

    public static void schema(Connection c) throws SQLException {
        try (Statement s = c.createStatement()) {
            s.execute("CREATE EXTENSION IF NOT EXISTS vector");
            s.execute("DROP INDEX IF EXISTS chunk_embedding");
            s.execute("DROP TABLE IF EXISTS chunk");
            s.execute("""
                    CREATE TABLE chunk (
                        id        bigserial PRIMARY KEY,
                        doc_id    int       NOT NULL,
                        body      text      NOT NULL,
                        embedding vector(256),
                        tsv       tsvector GENERATED ALWAYS AS (to_tsvector('simple', body)) STORED
                    )""");
        }
    }

    /** Rows arrive first, embeddings later. That gap is the whole failure. */
    public static void loadRows(Connection c, int rows) throws SQLException {
        c.setAutoCommit(false);
        try (PreparedStatement ins = c.prepareStatement(
                "INSERT INTO chunk(doc_id, body) VALUES (?, ?)")) {
            for (int i = 0; i < rows; i++) {
                ins.setInt(1, i);
                ins.setString(2, body(i));
                ins.addBatch();
                if (i % 1000 == 999) {
                    ins.executeBatch();
                }
            }
            ins.executeBatch();
        }
        c.commit();
        c.setAutoCommit(true);
    }

    /**
     * The backfill that forgets its transaction: each batch commits, then the
     * third one fails. Everything before the failure stays embedded.
     */
    public static long backfillBatchByBatch(Connection c, int failAtBatch) throws SQLException {
        long total = 0;
        for (int batch = 0; batch < 5; batch++) {
            if (batch == failAtBatch) {
                throw new SQLException("embedding service returned 500 on batch " + batch);
            }
            total += embedNext(c, 1000);
        }
        return total;
    }

    /** The same work, one transaction: it either happened or it did not. */
    public static long backfillOneTransaction(Connection c) throws SQLException {
        c.setAutoCommit(false);
        try {
            long done = embedNext(c, Integer.MAX_VALUE);
            c.commit();
            return done;
        } catch (SQLException e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(true);
        }
    }

    private static long embedNext(Connection c, int limit) throws SQLException {
        try (PreparedStatement sel = c.prepareStatement(
                "SELECT id, body FROM chunk WHERE embedding IS NULL ORDER BY id LIMIT ?")) {
            sel.setInt(1, limit);
            try (ResultSet rs = sel.executeQuery()) {
                List<long[]> ids = new ArrayList<>();
                List<String> bodies = new ArrayList<>();
                while (rs.next()) {
                    ids.add(new long[]{rs.getLong(1)});
                    bodies.add(rs.getString(2));
                }
                try (PreparedStatement upd = c.prepareStatement(
                        "UPDATE chunk SET embedding = ?::vector WHERE id = ?")) {
                    int n = 0;
                    for (int i = 0; i < ids.size(); i++) {
                        upd.setString(1, literal(vectorOf(ids.get(i)[0], bodies.get(i))));
                        upd.setLong(2, ids.get(i)[0]);
                        upd.addBatch();
                        if (++n % 500 == 0) {
                            upd.executeBatch();
                        }
                    }
                    upd.executeBatch();
                    return ids.size();
                }
            }
        }
    }

    /** One statement, and it is the drift alarm. */
    public static long unembedded(Connection c) throws SQLException {
        try (Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT count(*) FROM chunk WHERE embedding IS NULL")) {
            rs.next();
            return rs.getLong(1);
        }
    }

    public static void index(Connection c) throws SQLException {
        try (Statement s = c.createStatement()) {
            s.execute("DROP INDEX IF EXISTS chunk_embedding");
            s.execute("CREATE INDEX chunk_embedding ON chunk USING hnsw (embedding vector_cosine_ops)");
            s.execute("ANALYZE chunk");
        }
    }

    /** Ids in order, with the planner free to use or ignore the index. */
    public static List<Long> search(Connection c, double[] query, int k, boolean useIndex,
                                    int efSearch) throws SQLException {
        try (Statement s = c.createStatement()) {
            s.execute("SET enable_indexscan = " + useIndex);
            s.execute("SET enable_bitmapscan = " + useIndex);
            s.execute("SET hnsw.ef_search = " + efSearch);
        }
        List<Long> out = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id FROM chunk WHERE embedding IS NOT NULL ORDER BY embedding <=> ?::vector LIMIT ?")) {
            ps.setString(1, literal(query));
            ps.setInt(2, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(rs.getLong(1));
                }
            }
        }
        return out;
    }

    public static String literal(double[] v) {
        StringBuilder b = new StringBuilder("[").append(v[0]);
        for (int i = 1; i < v.length; i++) {
            b.append(',').append(v[i]);
        }
        return b.append(']').toString();
    }

    public static double[] embeddingOf(int docId) {
        return vectorOf(docId, body(docId));
    }

    /**
     * Trigram counts plus a deterministic per-row jitter, then unit length.
     *
     * <p>Without the jitter the corpus produces thousands of exact ties, and a
     * recall number computed over tied rows measures the tie-break, not the
     * index. The jitter is seeded by row id, so every run stores the same bytes.
     */
    static double[] vectorOf(long id, String text) {
        double[] v = EMBEDDER.embed(text);
        long state = id * 6364136223846793005L + 1442695040888963407L;
        for (int i = 0; i < v.length; i++) {
            state = state * 6364136223846793005L + 1442695040888963407L;
            v[i] += ((state >>> 40) / (double) (1L << 24) - 0.5) * 0.02;
        }
        return io.learning.jvmai.ep04.Vector.unit(v);
    }

    /** Five topics, so a keyword filter and a vector score can disagree on purpose. */
    public static String body(int i) {
        String[] topics = {
                "refund request for a late parcel sent overseas",
                "invoice correction for a duplicate charge on the card",
                "delivery window update for a domestic shipment",
                "password reset for an account locked after five attempts",
                "cancellation of a subscription renewed by mistake"
        };
        String[] adjectives = {"urgent", "repeat", "escalated", "partial", "disputed", "weekly",
                "final", "draft", "manual", "automated", "seasonal", "priority"};
        String[] nouns = {"customer", "merchant", "warehouse", "courier", "terminal", "ledger",
                "invoice", "ticket", "parcel", "account", "contract", "receipt"};
        String[] places = {"Hobart", "Perth", "Darwin", "Cairns", "Geelong", "Ballarat",
                "Newcastle", "Wollongong", "Toowoomba", "Bendigo", "Launceston", "Rockhampton"};
        return topics[i % 5] + ", " + adjectives[i % adjectives.length] + " "
                + nouns[(i / 5) % nouns.length] + " from " + places[(i / 7) % places.length]
                + ", case " + (100000 + i);
    }
}
