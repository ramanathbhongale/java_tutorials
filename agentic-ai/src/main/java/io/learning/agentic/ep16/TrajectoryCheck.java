package io.learning.agentic.ep16;

import java.util.List;

/**
 * Assert the trajectory, not the prose. The tool calls are what touch the world,
 * so they are the regression signal a build should fail on.
 */
public final class TrajectoryCheck {

    public record Expectation(List<String> calls, String stopReason) {

        public Expectation {
            calls = List.copyOf(calls);
        }
    }

    public record Actual(List<String> calls, String stopReason) {

        public Actual {
            calls = List.copyOf(calls);
        }
    }

    public static void assertMatches(Expectation expected, Actual actual) {
        if (!actual.calls().equals(expected.calls()) || !actual.stopReason().equals(expected.stopReason())) {
            throw new AssertionError("expected " + expected + " but got " + actual);
        }
    }
}
