package io.learning.agentic.ep16;

import java.util.List;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep16.Main */
public final class Main {

    public static void main(String[] args) {
        replaysTheRecordedReply();
        aStaleFixtureFailsLoudly();
        aChangedToolCallFailsEvenWithTheSameStopReason();
        System.out.println("ep16 self-check passed");
    }

    private static void replaysTheRecordedReply() {
        var model = new RecordedModel(
                RecordedModel.fixture(List.of("step1"), List.of(new RecordedModel.Reply("orders.read", "o-9"))));
        assert model.next("step1").tool().equals("orders.read");
    }

    private static void aStaleFixtureFailsLoudly() {
        var model = new RecordedModel(
                RecordedModel.fixture(List.of("step1"), List.of(new RecordedModel.Reply("orders.read", "o-9"))));
        try {
            model.next("step1 with a new prompt");
            throw new AssertionError("an unmatched request must fail, not pass");
        } catch (IllegalStateException expected) {
            assert expected.getMessage().contains("re-record");
        }
    }

    private static void aChangedToolCallFailsEvenWithTheSameStopReason() {
        var expected = new TrajectoryCheck.Expectation(List.of("orders.read", "refunds.write"), "final");
        var actual = new TrajectoryCheck.Actual(List.of("search", "refunds.write"), "final");
        try {
            TrajectoryCheck.assertMatches(expected, actual);
            throw new AssertionError("a different trajectory must fail the build");
        } catch (AssertionError expectedFailure) {
            assert expectedFailure.getMessage().contains("refunds.write");
        }
    }

    private Main() {
    }
}
