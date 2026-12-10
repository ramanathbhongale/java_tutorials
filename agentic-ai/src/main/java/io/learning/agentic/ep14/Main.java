package io.learning.agentic.ep14;

import java.util.List;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep14.Main */
public final class Main {

    public static void main(String[] args) {
        passingTrajectoriesScoreClean();
        aChangedToolCallFailsEvenWithTheSameAnswer();
        System.out.println("ep14 self-check passed");
    }

    private static void passingTrajectoriesScoreClean() {
        var cases = List.of(new Evaluator.Case("refund request",
                new Trajectory(List.of("orders.read", "refunds.write"))));
        var result = new Evaluator().evaluate(cases, input -> new Trajectory(List.of("orders.read", "refunds.write")));
        assert result.passed() == 1 && result.failed() == 0 : result;
    }

    private static void aChangedToolCallFailsEvenWithTheSameAnswer() {
        var cases = List.of(new Evaluator.Case("refund request",
                new Trajectory(List.of("orders.read", "refunds.write"))));
        var result = new Evaluator().evaluate(cases, input -> new Trajectory(List.of("orders.read", "orders.read")));
        assert result.failed() == 1 : "a different trajectory is a regression";
        assert result.failures().get(0).contains("refunds.write") : result.failures();
    }

    private Main() {
    }
}
