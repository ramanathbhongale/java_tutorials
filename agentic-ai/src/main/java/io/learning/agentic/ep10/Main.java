package io.learning.agentic.ep10;

import java.util.List;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep10.Main */
public final class Main {

    public static void main(String[] args) {
        childrenShareOneBudget();
        aGreedyChildExhaustsIt();
        System.out.println("ep10 self-check passed");
    }

    private static void childrenShareOneBudget() {
        var plan = new Supervisor(10).run(List.of(
                new Supervisor.Child("triage", 3), new Supervisor.Child("draft", 4)));
        assert plan.spent() == 7 && !plan.exhausted() : plan;
    }

    private static void aGreedyChildExhaustsIt() {
        var plan = new Supervisor(5).run(List.of(
                new Supervisor.Child("triage", 4), new Supervisor.Child("draft", 4)));
        assert plan.ran().equals(List.of("triage")) : "the second child must not start";
        assert plan.exhausted() : "budget exhaustion is reported, not thrown";
    }

    private Main() {
    }
}
