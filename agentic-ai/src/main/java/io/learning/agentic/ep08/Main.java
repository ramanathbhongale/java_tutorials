package io.learning.agentic.ep08;

import java.util.List;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep08.Main */
public final class Main {

    public static void main(String[] args) {
        keepsSourcesOnEverySnippet();
        saysSoWhenNothingMatched();
        System.out.println("ep08 self-check passed");
    }

    private static void keepsSourcesOnEverySnippet() {
        var tool = new RagTool((query, limit) -> List.of(
                new Retriever.Snippet("S1", "retries need a cap", "kb/retries.md")));
        var out = tool.run("retries");
        assert out.contains("[S1]") && out.contains("kb/retries.md")
                : "a snippet without its source is unverifiable";
    }

    private static void saysSoWhenNothingMatched() {
        var tool = new RagTool((query, limit) -> List.of());
        assert tool.run("unindexed topic").startsWith("no matches")
                : "an empty result must be stated, not returned as empty text";
    }

    private Main() {
    }
}
