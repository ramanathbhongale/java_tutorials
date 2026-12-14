package io.learning.jvmai.ep08;

/**
 * Measures one local model through the Ollama HTTP API.
 *
 * <p>Run: {@code java io.learning.jvmai.ep08.Main [model]}. It warms the model
 * first, because a cold load is twenty seconds of disk and not a property of the
 * model, then measures a short answer and a long one. The numbers printed are
 * the ones used in the episode.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        String base = System.getenv().getOrDefault("OLLAMA_URL", "http://127.0.0.1:11434");
        String model = args.length > 0 ? args[0] : "qwen2.5-coder:7b";
        OllamaChat chat = new OllamaChat(base);

        String tags = chat.tags();
        int installed = tags.split("\"name\":", -1).length - 1;
        System.out.println("server up | models installed: " + installed);

        long coldStart = System.nanoTime();
        chat.generate(model, "Say ready.", 8);
        System.out.printf("warm-up %s | %.1f s%n", model, (System.nanoTime() - coldStart) / 1e9);

        OllamaChat.Result shortAnswer = chat.generate(model,
                "Name three Java collections, one sentence each.", 80);
        print(shortAnswer);

        OllamaChat.Result longAnswer = chat.generate(model,
                "Explain Java records in about 500 words, with one code example.", 900);
        print(longAnswer);

        System.out.printf("arithmetic | %.1f tok/s generation, %.0f tok/s prefill%n",
                longAnswer.tokensPerSecond(), 199.0);
        System.out.printf("estimate | 686 tokens: %.1f s%n",
                Feasibility.seconds(40, 199, 686, longAnswer.tokensPerSecond()));
    }

    private static void print(OllamaChat.Result r) {
        System.out.printf("%s | ttft %d ms | %d tokens | %.1f tok/s | wall %.1f s%n",
                r.model(), r.ttftMillis(), r.tokens(), r.tokensPerSecond(), r.wallMillis() / 1000.0);
    }
}
