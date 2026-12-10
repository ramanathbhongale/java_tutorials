package io.learning.agentic.ep23;

import java.util.List;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep23.Main */
public final class Main {

    public static void main(String[] args) {
        acceptedOnlyWhenTheSignalAgrees();
        rejectionSaysWhy();
        anUncheckableCritiqueIsNotProgress();
        System.out.println("ep23 self-check passed");
    }

    private static void acceptedOnlyWhenTheSignalAgrees() {
        var accepted = new Reflexion().reflect("prices rose", critique -> true);
        assert accepted.accepted() : accepted;
        assert accepted.note().contains("external check") : accepted.note();
    }

    private static void rejectionSaysWhy() {
        var rejected = new Reflexion().reflect("prices rose", critique -> false);
        assert !rejected.accepted() : "a critique nothing confirms is an opinion";
        assert rejected.note().contains("opinion") : rejected.note();
    }

    private static void anUncheckableCritiqueIsNotProgress() {
        int accepted = 0;
        for (var attempt : new Reflexion().history(List.of("a", "b", "c"), critique -> false)) {
            if (attempt.accepted()) {
                accepted++;
            }
        }
        assert accepted == 0 : "no signal means no accepted reflection, however many rounds";
    }

    private Main() {
    }
}
