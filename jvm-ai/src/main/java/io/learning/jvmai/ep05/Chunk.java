package io.learning.jvmai.ep05;

/** One retrievable unit: which document, which position, and the text itself. */
public record Chunk(String docId, int ordinal, String text) {

    public Chunk {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("a chunk cannot be empty");
        }
    }
}
