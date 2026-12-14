package io.learning.jvmai.ep02;

/**
 * Self-check for episode 2. Runs with assertions on:
 * {@code java -ea -cp target/classes io.learning.jvmai.ep02.Main}
 *
 * <p>Both assistants reach the same answer through a tool call, with no network
 * and no API key. The claim on the slide is "same feature twice" and this is
 * the proof: one port, two wirings, one expected string.
 */
public final class Main {

    private static final String QUESTION = "How much warranty is left on this order?";
    private static final String EXPECTED =
            "The current order has " + Warranty.DAYS + " days of warranty.";

    public static void main(String[] args) {
        langChain4jAssistantAnswersThroughTheTool();
        springAiAssistantAnswersThroughTheTool();
        System.out.println("ep02 self-check passed");
    }

    private static void langChain4jAssistantAnswersThroughTheTool() {
        Assistant assistant = new LangChain4jAssistant();
        String answer = assistant.ask(QUESTION);
        assert EXPECTED.equals(answer) : answer;
    }

    private static void springAiAssistantAnswersThroughTheTool() {
        Assistant assistant = new SpringAiAssistant();
        String answer = assistant.ask(QUESTION);
        assert EXPECTED.equals(answer) : answer;
    }
}
