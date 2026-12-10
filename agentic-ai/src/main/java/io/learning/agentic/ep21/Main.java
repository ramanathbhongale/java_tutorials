package io.learning.agentic.ep21;

import java.time.Instant;
import java.util.Map;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep21.Main */
public final class Main {

    public static void main(String[] args) {
        completeRecordAnswersTheAuditor();
        missingReasonIsRefused();
        System.out.println("ep21 self-check passed");
    }

    private static void completeRecordAnswersTheAuditor() {
        var record = new AuditRecord("run-1", "ram", "refund", "customer asked, policy allows",
                "mid-tier", "refunds.write", "billing-mcp", Instant.now(), Map.of("orderId", "o-9"));
        String line = record.summary();
        assert line.contains("ram") && line.contains("refund") && line.contains("billing-mcp") : line;
    }

    private static void missingReasonIsRefused() {
        try {
            new AuditRecord("run-1", "ram", "refund", " ", "mid-tier", null, null, Instant.now(), Map.of());
            throw new AssertionError("an audit record without a reason is not auditable");
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("reason");
        }
    }

    private Main() {
    }
}
