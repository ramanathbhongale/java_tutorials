package io.learning.agentic.ep08;

import java.util.List;

/**
 * A retrieval tool. It returns sources with every snippet, and tells the model
 * honestly when nothing matched, because an empty result is information.
 */
public final class RagTool implements io.learning.agentic.ep06.Tool.Reader {

    private final Retriever retriever;

    public RagTool(Retriever retriever) {
        this.retriever = retriever;
    }

    @Override
    public String name() {
        return "search";
    }

    @Override
    public String run(String query) {
        List<Retriever.Snippet> hits = retriever.search(query, 3);
        if (hits.isEmpty()) {
            return "no matches for the query. Try a broader term or a different source.";
        }
        var sb = new StringBuilder();
        for (var hit : hits) {
            sb.append('[').append(hit.id()).append("] ").append(hit.text())
              .append("  (").append(hit.uri()).append(")\n");
        }
        return sb.toString();
    }
}
