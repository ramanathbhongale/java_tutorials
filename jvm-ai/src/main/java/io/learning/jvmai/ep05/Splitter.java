package io.learning.jvmai.ep05;

import java.util.ArrayList;
import java.util.List;

/**
 * Splits on paragraph boundaries first, then packs paragraphs into a size
 * budget, then repeats the tail of a chunk at the head of the next one.
 *
 * <p>Character windows cut sentences in half and cut meaning at arbitrary
 * places. Paragraph packing keeps the boundary the writer already chose, and
 * only falls back to character windows for a paragraph that is too big alone.
 */
public final class Splitter {

    private final int size;
    private final int overlap;

    public Splitter(int size, int overlap) {
        if (overlap >= size) {
            throw new IllegalArgumentException(
                    "overlap " + overlap + " must be smaller than size " + size);
        }
        this.size = size;
        this.overlap = overlap;
    }

    public List<Chunk> split(String docId, String text) {
        List<Chunk> chunks = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (String paragraph : text.split("\\n\\s*\\n")) {
            String block = paragraph.strip();
            if (block.isEmpty()) {
                continue;
            }
            for (String piece : fit(block)) {
                if (current.length() > 0 && current.length() + piece.length() + 2 > size) {
                    chunks.add(new Chunk(docId, chunks.size(), current.toString().strip()));
                    String tail = current.substring(Math.max(0, current.length() - overlap));
                    current.setLength(0);
                    current.append(tail).append(' ');
                }
                if (current.length() + piece.length() + 2 > size) {
                    // A single paragraph larger than the budget: window it, and
                    // keep the tail so the next window starts with context.
                    chunks.add(new Chunk(docId, chunks.size(), piece.strip()));
                    current.setLength(0);
                    current.append(piece.substring(Math.max(0, piece.length() - overlap))).append(' ');
                    continue;
                }
                current.append(piece).append('\n');
            }
        }
        if (current.length() > 0) {
            chunks.add(new Chunk(docId, chunks.size(), current.toString().strip()));
        }
        return chunks;
    }

    private List<String> fit(String block) {
        if (block.length() <= size) {
            return List.of(block);
        }
        List<String> pieces = new ArrayList<>();
        for (int start = 0; start < block.length(); start += size) {
            pieces.add(block.substring(start, Math.min(block.length(), start + size)));
        }
        return pieces;
    }
}
