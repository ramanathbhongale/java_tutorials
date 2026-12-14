package io.learning.jvmai.ep01;

import java.net.URI;
import java.time.Duration;

/**
 * Self-check for episode 1. Runs with assertions on:
 * {@code java -ea -cp target/classes io.learning.jvmai.ep01.Main}
 *
 * <p>No network: every claim here is about the numbers and the documented
 * defaults, so the check is deterministic and runs in CI.
 */
public final class Main {

    private static final URI ENDPOINT = URI.create("https://example.invalid/v1/chat");

    public static void main(String[] args) {
        defaultIsNoTimeout();
        requestCarriesReadTimeout();
        budgetStopsBeforeTheGateway();
        statusCodesDecideRetry();
        System.out.println("ep01 self-check passed");
    }

    /** HttpRequest.Builder javadoc: not setting a timeout is the same as infinite. */
    private static void defaultIsNoTimeout() {
        var request = HostedCall.withoutTimeout(ENDPOINT);
        assert request.timeout().isEmpty() : "JDK default changed: " + request.timeout();
    }

    private static void requestCarriesReadTimeout() {
        var request = HostedCall.request(ENDPOINT, HostedCall.READ, "{}");
        assert request.timeout().orElseThrow().equals(HostedCall.READ) : request.timeout();
        assert request.method().equals("POST") : request.method();
    }

    /** Worst case must be two attempts, and still under a 30 s caller deadline. */
    private static void budgetStopsBeforeTheGateway() {
        var budget = Budget.of(HostedCall.BUDGET);
        assert budget.canRetry(HostedCall.READ) : "one attempt must fit";

        budget.spend(HostedCall.READ);
        assert budget.canRetry(HostedCall.READ) : "two attempts must fit";

        budget.spend(HostedCall.READ);
        assert !budget.canRetry(HostedCall.READ) : "three attempts must not fit";
        assert budget.left().compareTo(Duration.ZERO) > 0 : budget.left();

        var worstCase = HostedCall.READ.multipliedBy(2);
        var gateway = Duration.ofSeconds(30);
        assert worstCase.compareTo(gateway) < 0 : worstCase + " must stay under " + gateway;
        assert HostedCall.BUDGET.compareTo(gateway) < 0 : "budget must be under the gateway";
        assert HostedCall.CONNECT.compareTo(HostedCall.READ) < 0 : "connect is a subset of read";
    }

    private static void statusCodesDecideRetry() {
        assert HostedCall.retryable(429) : "rate limit is retryable";
        assert HostedCall.retryable(503) : "unavailable is retryable";
        assert !HostedCall.retryable(400) : "bad request is not";
        assert !HostedCall.retryable(401) : "auth failure is not";
        assert !HostedCall.retryable(200) : "success is not";
    }
}
