package io.learning.jvmai.ep08;

/**
 * The arithmetic that decides whether a local model is usable for a feature.
 *
 * <p>No benchmark is needed. Take the measured generation speed, the number of
 * tokens the answer needs, and the prefill speed, and you get a wall clock. If
 * the answer is longer than the person's patience, the model is the wrong size
 * for the job, and a faster one is not a tuning problem.
 */
public final class Feasibility {

    private Feasibility() {
    }

    public static double seconds(int promptTokens, double prefillPerSecond,
                                 int answerTokens, double generatePerSecond) {
        if (prefillPerSecond <= 0 || generatePerSecond <= 0) {
            throw new IllegalArgumentException("speeds must be positive");
        }
        return promptTokens / prefillPerSecond + answerTokens / generatePerSecond;
    }

    public static void main(String[] args) {
        // Measured on this laptop, qwen2.5-coder:7b, 2026-12-15.
        double prefill = 199;
        double generate = 9.4;
        double twoSentences = seconds(40, prefill, 60, generate);
        double fiveHundredWords = seconds(40, prefill, 686, generate);
        double eightThousandTokenPrompt = seconds(8000, prefill, 200, generate);
        System.out.printf("60 tokens  %.1f s%n", twoSentences);
        System.out.printf("686 tokens %.1f s%n", fiveHundredWords);
        System.out.printf("8k prompt  %.1f s%n", eightThousandTokenPrompt);
        if (fiveHundredWords < 70 || fiveHundredWords > 80) {
            throw new IllegalStateException("arithmetic drifted from the measured 73.8 s");
        }
        if (eightThousandTokenPrompt < 60) {
            throw new IllegalStateException("an 8k prompt cannot be this cheap at 199 tok/s prefill");
        }
    }
}
