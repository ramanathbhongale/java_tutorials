package io.learning.jvmai.ep12;

import io.learning.jvmai.ep08.OllamaChat;

import java.time.Duration;

/**
 * Two hundred requests, one server, three client shapes.
 *
 * <p>The server is a local Ollama with one generation slot, which is what the
 * measurement is for: it makes the queue visible. A hosted provider has more
 * slots and a rate limit instead, and the same table answers the same question,
 * which is where the wait lands and who pays for it.
 */
public final class Main {

    private static final int REQUESTS = 200;
    private static final String PROMPT = "Name one Java collection, one sentence.";
    private static final int MAX_TOKENS = 20;
    private static final Duration DEADLINE = Duration.ofSeconds(10);

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        String base = System.getenv().getOrDefault("OLLAMA_URL", "http://127.0.0.1:11434");
        OllamaChat chat = new OllamaChat(base);
        chat.tags();
        Load load = new Load(chat, "qwen2.5:3b", PROMPT, MAX_TOKENS, DEADLINE);
        chat.generate("qwen2.5:3b", PROMPT, MAX_TOKENS);

        System.out.println("mode      | result      | latency p50 p95 p99 | billed tokens | wall");
        Load.Stats unbounded = load.unbounded(REQUESTS);
        System.out.println(unbounded.row());
        Load.Stats capped = load.capped(REQUESTS, 1);
        System.out.println(capped.row());
        Load.Stats budget = load.budget(REQUESTS, 1, 20, DEADLINE);
        System.out.println(budget.row());

        if (capped.timeout() > 0) {
            throw new IllegalStateException("capped run still timed out: " + capped);
        }
        if (unbounded.timeout() == 0) {
            throw new IllegalStateException("unbounded run did not hit the deadline: " + unbounded);
        }
        if (budget.ok() + budget.shed() + budget.timeout() != REQUESTS) {
            throw new IllegalStateException("budget run lost a request: " + budget);
        }
        if (budget.p99() > DEADLINE.toSeconds() + 1) {
            throw new IllegalStateException("budget run broke its own deadline: " + budget);
        }
        System.out.printf("unbounded timeouts: %d of %d%n", unbounded.timeout(), REQUESTS);
        System.out.printf("budget refused: %d of %d, in %.1f s%n", budget.shed(), REQUESTS, budget.wallSeconds());
        System.out.printf("capped p99 against a 10 s deadline: %.1f s%n", capped.p99());
        System.out.printf("billed tokens per answered request: %.1f%n",
                (double) capped.tokens() / Math.max(1, capped.ok()));
    }
}
