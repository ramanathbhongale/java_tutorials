package io.learning.agentic.ep05;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep05.Main */
public final class Main {

    public static void main(String[] args) {
        addWorks();
        outOfRangeIsRejectedWithAUsefulMessage();
        System.out.println("ep05 self-check passed");
    }

    private static void addWorks() {
        var tool = new CalculatorTool();
        assert tool.add(2, 3) == 5;
        assert tool.add(-1000, 1000) == 0;
    }

    private static void outOfRangeIsRejectedWithAUsefulMessage() {
        try {
            new CalculatorTool().add(5000, 1);
            throw new AssertionError("out of range input must be rejected");
        } catch (IllegalArgumentException expected) {
            var message = expected.getMessage();
            assert message.contains("5000") && message.contains("-1000..1000")
                    : "the error must name the value and the allowed range: " + message;
        }
    }

    private Main() {
    }
}
