package io.learning.agentic.ep14;

import java.util.List;

/**
 * Scores the trajectory, not the sentence. A run that changed its tool calls has
 * changed behaviour, even when the final prose looks identical.
 */
public final class Evaluator {

    public record Case(String input, Trajectory expected) {
    }

    public record Result(int passed, int failed, List<String> failures) {
    }

    public Result evaluate(List<Case> cases, java.util.function.Function<String, Trajectory> run) {
        int passed = 0;
        var failures = new java.util.ArrayList<String>();
        for (Case testCase : cases) {
            Trajectory actual = run.apply(testCase.input());
            if (actual.calls().equals(testCase.expected().calls())) {
                passed++;
            } else {
                failures.add(testCase.input() + ": expected " + testCase.expected().calls()
                        + " but got " + actual.calls());
            }
        }
        return new Result(passed, failures.size(), List.copyOf(failures));
    }
}
