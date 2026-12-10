package io.learning.agentic.ep18;

import java.time.Duration;
import java.time.Instant;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep18.Main */
public final class Main {

    public static void main(String[] args) {
        grantAllowsExactlyOneCall();
        wrongResourceIsRefused();
        expiredCapabilityIsRefused();
        System.out.println("ep18 self-check passed");
    }

    private static void grantAllowsExactlyOneCall() {
        var capability = Capability.grant("agent", "refund", "order-9", Duration.ofMinutes(5));
        new Authorizer(java.util.List.of(capability)).require("refund", "order-9");
    }

    private static void wrongResourceIsRefused() {
        var capability = Capability.grant("agent", "refund", "order-9", Duration.ofMinutes(5));
        try {
            new Authorizer(java.util.List.of(capability)).require("refund", "order-10");
            throw new AssertionError("a capability for order-9 must not cover order-10");
        } catch (SecurityException expected) {
            assert expected.getMessage().contains("no capability");
        }
    }

    private static void expiredCapabilityIsRefused() {
        var stale = new Capability("agent", "refund", "order-9", Instant.now().minusSeconds(1));
        try {
            new Authorizer(java.util.List.of(stale)).require("refund", "order-9");
            throw new AssertionError("an expired capability must not work");
        } catch (SecurityException expected) {
            assert expected.getMessage().contains("expired");
        }
    }

    private Main() {
    }
}
