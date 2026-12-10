package io.learning.agentic.ep17;

import java.util.List;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep17.Main */
public final class Main {

    public static void main(String[] args) {
        refundCapIsEnforcedInTheTool();
        classificationPutsWritesFirst();
        highestRiskComesFirst();
        System.out.println("ep17 self-check passed");
    }

    private static void refundCapIsEnforcedInTheTool() {
        assert new Refund("o-1", 9_999).amountCents() == 9_999;
        try {
            new Refund("o-1", 10_001);
            throw new AssertionError("the cap must reject anything above it");
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("policy");
        }
    }

    private static void classificationPutsWritesFirst() {
        assert BlastRadius.classify(false, true, false) == BlastRadius.Severity.LOW;
        assert BlastRadius.classify(true, true, false) == BlastRadius.Severity.MEDIUM;
        assert BlastRadius.classify(true, false, true) == BlastRadius.Severity.HIGH;
    }

    private static void highestRiskComesFirst() {
        var sorted = BlastRadius.sorted(List.of(
                new BlastRadius.Tool("search", BlastRadius.Severity.LOW, "reads a public page"),
                new BlastRadius.Tool("refund", BlastRadius.Severity.HIGH, "money leaves")));
        assert sorted.get(0).name().equals("refund") : sorted;
    }

    private Main() {
    }
}
