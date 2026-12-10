package io.learning.agentic.ep23;

import java.util.List;

/**
 * Self-critique without ground truth drifts. A reflection is only accepted when
 * an external signal agrees with it, or when it makes the failure checkable.
 */
public final class Reflexion {

    /** The external signal: a test, a schema check, a human, a diff. */
    public interface Signal {
        boolean confirms(String critique);
    }

    public record Attempt(String answer, String critique, boolean accepted, String note) {
    }

    public Attempt reflect(String answer, Signal signal) {
        if (answer == null || answer.isBlank()) {
            throw new IllegalArgumentException("nothing to reflect on");
        }
        String critique = "the answer does not cite a source";
        boolean accepted = signal.confirms(critique);
        return new Attempt(answer, critique, accepted,
                accepted ? "accepted: an external check agreed" : "rejected: no external signal, so this is an opinion");
    }

    public List<Attempt> history(List<String> answers, Signal signal) {
        return answers.stream().map(a -> reflect(a, signal)).toList();
    }
}
