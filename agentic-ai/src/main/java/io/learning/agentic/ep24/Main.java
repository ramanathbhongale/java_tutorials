package io.learning.agentic.ep24;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep24.Main */
public final class Main {

    public static void main(String[] args) {
        bindingPinsVersionAndScope();
        latestIsNotAVersion();
        writeServerNeedsApproval();
        System.out.println("ep24 self-check passed");
    }

    private static void bindingPinsVersionAndScope() {
        var binding = new ServerBinding("billing-mcp", "2025-06-18", "billing:read", true);
        assert binding.serverId().equals("billing-mcp");
        assert !binding.needsApprovalFor("read") : "a pinned read-only server needs no gate";
    }

    private static void latestIsNotAVersion() {
        try {
            new ServerBinding("billing-mcp", "latest", "billing:read", true);
            throw new AssertionError("'latest' means the server can change under you");
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("latest");
        }
    }

    private static void writeServerNeedsApproval() {
        var binding = new ServerBinding("billing-mcp", "2025-06-18", "billing:write", false);
        assert binding.needsApprovalFor("refund") : "a write through a third party gets a human";
        assert !binding.needsApprovalFor("read") : "reading through it does not";
    }

    private Main() {
    }
}
