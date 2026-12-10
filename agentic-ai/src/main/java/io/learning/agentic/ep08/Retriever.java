package io.learning.agentic.ep08;

import java.util.List;

/** Retrieval as a call the agent makes, not a prefix you paste into the prompt. */
public interface Retriever {

    List<Snippet> search(String query, int limit);

    record Snippet(String id, String text, String uri) {
    }
}
