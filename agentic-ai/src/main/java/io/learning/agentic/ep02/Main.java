package io.learning.agentic.ep02;

import java.util.List;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep02.Main */
public final class Main {

    public static void main(String[] args) {
        finalAnswerWins();
        budgetEndsTheRun();
        repeatedCallWithNoChangeStops();
        repeatAfterAChangeIsAllowed();
        System.out.println("ep02 self-check passed");
    }

    private static void finalAnswerWins() {
        var rule = new StopRule(5);
        assert rule.decide(0, "done", null, false) instanceof Stop.Final;
    }

    private static void budgetEndsTheRun() {
        var rule = new StopRule(2);
        assert rule.decide(0, null, "search:a", true) == null;
        assert rule.decide(1, null, "search:b", true) instanceof Stop.Budget;
    }

    private static void repeatedCallWithNoChangeStops() {
        var rule = new StopRule(10);
        assert rule.decide(0, null, "search:a", false) == null;
        assert rule.decide(1, null, "search:a", false) instanceof Stop.NoProgress
                : "an exact repeat with no state change must stop the run";
    }

    private static void repeatAfterAChangeIsAllowed() {
        var rule = new StopRule(10);
        assert rule.decide(0, null, "search:a", true) == null;
        assert rule.decide(1, null, "search:a", true) == null
                : "polling that changes state is not a stuck loop";
    }

    private Main() {
    }

    private static List<String> unused() {
        return List.of();
    }
}
