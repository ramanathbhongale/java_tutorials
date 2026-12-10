package io.learning.agentic.ep07;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep07.Main */
public final class Main {

    public static void main(String[] args) {
        bindsAValidReply();
        missingFieldNamesTheField();
        outOfRangeIsRejected();
        System.out.println("ep07 self-check passed");
    }

    private static void bindsAValidReply() {
        var answer = StructuredParser.parse(
                "{\"claim\":\"prices rose\",\"source\":\"doc-7\",\"confidence\":80}");
        assert answer.confidence() == 80;
        assert answer.source().equals("doc-7");
    }

    private static void missingFieldNamesTheField() {
        try {
            StructuredParser.parse("{\"claim\":\"prices rose\",\"confidence\":80}");
            throw new AssertionError("a missing source must fail");
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("source") : expected.getMessage();
        }
    }

    private static void outOfRangeIsRejected() {
        try {
            StructuredParser.parse("{\"claim\":\"x\",\"source\":\"y\",\"confidence\":140}");
            throw new AssertionError("confidence over 100 must fail");
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("0..100");
        }
    }

    private Main() {
    }
}
