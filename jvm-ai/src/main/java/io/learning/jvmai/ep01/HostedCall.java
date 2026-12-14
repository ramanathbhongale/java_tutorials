package io.learning.jvmai.ep01;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.Optional;

/**
 * A hosted model call, with the three limits that matter.
 *
 * <p>Without a request timeout the JDK waits forever: the javadoc says so. A
 * connect timeout bounds only the TCP handshake, so it cannot cover a slow
 * answer. The retry budget is the only limit that bounds the whole call.
 */
public final class HostedCall {

    /** TCP handshake only. Says nothing about how long the answer takes. */
    public static final Duration CONNECT = Duration.ofSeconds(2);

    /** One attempt, from send to body. Keep it under the gateway's limit. */
    public static final Duration READ = Duration.ofSeconds(12);

    /** All attempts together. Must be smaller than the caller's deadline. */
    public static final Duration BUDGET = Duration.ofSeconds(25);

    private final HttpClient http;
    private final URI endpoint;

    public HostedCall(URI endpoint) {
        this.endpoint = endpoint;
        this.http = HttpClient.newBuilder().connectTimeout(CONNECT).build();
    }

    /** The value you meant to send, so the slide and the code agree. */
    public static HttpRequest request(URI endpoint, Duration timeout, String json) {
        return HttpRequest.newBuilder(endpoint)
                .timeout(timeout)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
    }

    /** No timeout, for the test that shows the default. Never use this to send. */
    public static HttpRequest withoutTimeout(URI endpoint) {
        return HttpRequest.newBuilder(endpoint).build();
    }

    /** A 5xx or a 429 is worth another attempt. A 4xx will fail the same way. */
    public static boolean retryable(int status) {
        return status == 429 || status / 100 == 5;
    }

    public Optional<String> ask(String json) {
        Budget budget = Budget.of(BUDGET);
        while (true) {
            try {
                HttpResponse<String> response = http.send(
                        request(endpoint, READ, json), HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() / 100 == 2) {
                    return Optional.of(response.body());
                }
                if (!retryable(response.statusCode())) {
                    return Optional.empty();
                }
            } catch (HttpTimeoutException slow) {
                // The budget decides what happens next, not the exception.
            } catch (IOException broken) {
                // Connection reset, DNS failure: same decision.
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return Optional.empty();
            }
            budget.spend(READ);
            if (!budget.canRetry(READ)) {
                return Optional.empty();
            }
        }
    }
}
