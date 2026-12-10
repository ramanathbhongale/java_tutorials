package io.learning.agentic.ep20;

import java.util.List;
import java.util.Map;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep20.Main */
public final class Main {

    public static void main(String[] args) {
        reversibleActionNeedsNoHuman();
        irreversibleActionNeedsTheExactArguments();
        actionOffTheAllowListIsRefused();
        System.out.println("ep20 self-check passed");
    }

    private static void reversibleActionNeedsNoHuman() {
        var gate = new ApprovalGate(List.of("read"), request -> false);
        var decision = gate.check(new ApprovalGate.Request("read", Map.of("id", "o-9"), false));
        assert decision.allowed() : decision;
    }

    private static void irreversibleActionNeedsTheExactArguments() {
        var seen = new java.util.ArrayList<Map<String, String>>();
        var gate = new ApprovalGate(List.of("refund"), request -> {
            seen.add(request.arguments());
            return false;
        });
        var decision = gate.check(new ApprovalGate.Request("refund", Map.of("orderId", "o-9", "amount", "900"), true));
        assert !decision.allowed() : "a declined approval must block the action";
        assert decision.reason().contains("declined") : decision;
        assert seen.get(0).get("amount").equals("900") : "the human must see the amount";
    }

    private static void actionOffTheAllowListIsRefused() {
        var gate = new ApprovalGate(List.of("read"), request -> true);
        var decision = gate.check(new ApprovalGate.Request("delete", Map.of(), true));
        assert !decision.allowed() : decision;
        assert decision.reason().contains("allow-list") : decision;
    }

    private Main() {
    }
}
