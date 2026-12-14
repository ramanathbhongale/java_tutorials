package io.learning.jvmai.ep07;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Exact scan against HNSW: same rows, same queries, same machine. */
public final class Bench {

    public record Run(int efSearch, double recallAt10, double p50Millis) {
    }

    public record Sweep(double exactP50Millis, List<Run> runs) {
    }

    public static double recall(List<Long> exact, List<Long> approximate) {
        if (exact.isEmpty()) {
            return 0;
        }
        int hits = 0;
        for (Long id : exact) {
            if (approximate.contains(id)) {
                hits++;
            }
        }
        return hits / (double) exact.size();
    }

    public static double p50(List<Double> samples) {
        List<Double> sorted = new ArrayList<>(samples);
        sorted.sort(null);
        return sorted.get(sorted.size() / 2);
    }

    /** The answer key: the true top ten, computed without the index. */
    public static List<List<Long>> exact(Connection c, int queries, int k) throws SQLException {
        List<List<Long>> out = new ArrayList<>();
        for (int i = 0; i < queries; i++) {
            out.add(Pg.search(c, Pg.embeddingOf(i * 7), k, false, 40));
        }
        return out;
    }

    /**
     * Recall@k with the index on. The HNSW graph is built with random levels, so
     * the same data can score differently after a rebuild. One run is a sample.
     */
    public static double recallAt(Connection c, List<List<Long>> answerKey, int k, int ef)
            throws SQLException {
        double sum = 0;
        for (int i = 0; i < answerKey.size(); i++) {
            List<Long> got = Pg.search(c, Pg.embeddingOf(i * 7), k, true, ef);
            sum += recall(answerKey.get(i), got);
        }
        return sum / answerKey.size();
    }

    /** Latency and recall across ef_search values, one index build. */
    public static Sweep sweep(Connection c, int queries, int k) throws SQLException {
        List<List<Long>> answerKey = exact(c, queries, k);
        List<Double> exactTimes = new ArrayList<>();
        for (int i = 0; i < queries; i++) {
            long t0 = System.nanoTime();
            Pg.search(c, Pg.embeddingOf(i * 7), k, false, 40);
            exactTimes.add((System.nanoTime() - t0) / 1_000_000.0);
        }
        List<Run> runs = new ArrayList<>();
        for (int ef : new int[]{10, 40, 100}) {
            List<Double> times = new ArrayList<>();
            double recallSum = 0;
            for (int round = 0; round < 3; round++) {
                for (int i = 0; i < queries; i++) {
                    long t0 = System.nanoTime();
                    List<Long> got = Pg.search(c, Pg.embeddingOf(i * 7), k, true, ef);
                    times.add((System.nanoTime() - t0) / 1_000_000.0);
                    if (round == 0) {
                        recallSum += recall(answerKey.get(i), got);
                    }
                }
            }
            runs.add(new Run(ef, recallSum / queries, p50(times)));
        }
        return new Sweep(p50(exactTimes), runs);
    }

    /** Keyword and vector in one query, scored as a weighted sum. */
    public static List<Long> hybrid(Connection c, String words, double[] vector, int k)
            throws SQLException {
        List<Long> out = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("""
                SELECT id
                FROM chunk
                WHERE embedding IS NOT NULL
                ORDER BY 0.5 * ts_rank(tsv, plainto_tsquery('simple', ?))
                       + 0.5 * (1 - (embedding <=> ?::vector))
                DESC
                LIMIT ?""")) {
            ps.setString(1, words);
            ps.setString(2, Pg.literal(vector));
            ps.setInt(3, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(rs.getLong(1));
                }
            }
        }
        return out;
    }
}
