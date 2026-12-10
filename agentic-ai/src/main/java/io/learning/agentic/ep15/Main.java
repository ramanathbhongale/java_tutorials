package io.learning.agentic.ep15;

import java.util.List;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep15.Main */
public final class Main {

    public static void main(String[] args) {
        strictLimitsAllowNoNetworkAndNoMounts();
        hostMountsAreRefused();
        codeRunnerIsRefusedCredentials();
        System.out.println("ep15 self-check passed");
    }

    private static void strictLimitsAllowNoNetworkAndNoMounts() {
        var limits = Limits.strict();
        assert !limits.network() : "network off by default";
        assert limits.hostPaths().isEmpty() : "no host mounts by default";
        assert limits.deadlineMillis() > 0 : "a step without a deadline runs until you notice";
    }

    private static void hostMountsAreRefused() {
        try {
            new Limits(false, List.of("/home/raman/repo"), 1_000, 10_000);
            throw new AssertionError("mounting the home directory must be refused");
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("/home/raman/repo");
        }
    }

    private static void codeRunnerIsRefusedCredentials() {
        var none = new ToolIdentity("run_code", null);
        assert !none.hasCredentials() : "the sandbox runs with no secrets";

        try {
            new ToolIdentity("run_code", "prod-db");
            throw new AssertionError("a credential on run_code is the incident");
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("run_code");
        }
    }

    private Main() {
    }
}
