package io.learning.agentic.ep10;

import java.util.ArrayList;
import java.util.List;

/**
 * A supervisor is a workflow over children with a shared budget. Most multi-agent
 * systems are exactly this, and calling them agents hides the cost.
 */
public final class Supervisor {

    private final int budgetSteps;

    public Supervisor(int budgetSteps) {
        if (budgetSteps < 1) {
            throw new IllegalArgumentException("budgetSteps must be at least 1");
        }
        this.budgetSteps = budgetSteps;
    }

    public record Child(String name, int steps) {
    }

    public record Plan(List<String> ran, int spent, boolean exhausted) {
    }

    public Plan run(List<Child> children) {
        var ran = new ArrayList<String>();
        int spent = 0;
        for (Child child : children) {
            if (spent + child.steps() > budgetSteps) {
                return new Plan(List.copyOf(ran), spent, true);
            }
            ran.add(child.name());
            spent += child.steps();
        }
        return new Plan(List.copyOf(ran), spent, false);
    }
}
