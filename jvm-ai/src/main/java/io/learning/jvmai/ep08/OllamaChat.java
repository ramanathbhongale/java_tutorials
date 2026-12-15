package io.learning.jvmai.ep08;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * A streaming client for the Ollama generate endpoint, in the JDK's own HTTP client.
 *
 * <p>Two clocks matter and they are not the same clock. Time to first token is
 * what a person feels. Tokens per second is what decides whether the answer is
 * finished before the person leaves. The server reports both in the final line,
 * and the client measures the wall clock so the two can be compared.
 */
public final class OllamaChat {

    public record Result(String model, long ttftMillis, int tokens, int promptTokens,
                         double tokensPerSecond, long wallMillis, String text) {
    }

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final String base;

    public OllamaChat(String base) {
        this.base = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
    }

    public Result generate(String model, String prompt, int maxTokens)
            throws IOException, InterruptedException {
        return generate(model, prompt, maxTokens, -1);
    }

    /**
     * Same call, with the GPU split under control: 0 keeps every layer on the
     * CPU, a negative value leaves the server's own default alone.
     */
    public Result generate(String model, String prompt, int maxTokens, int numGpu)
            throws IOException, InterruptedException {
        String options = "{\"num_predict\":" + maxTokens + ",\"temperature\":0"
                + (numGpu >= 0 ? ",\"num_gpu\":" + numGpu : "") + "}";
        String body = "{\"model\":\"" + escape(model) + "\",\"prompt\":\"" + escape(prompt)
                + "\",\"stream\":true,\"options\":" + options + "}";
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + "/api/generate"))
                .timeout(Duration.ofMinutes(30))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        long start = System.nanoTime();
        long firstToken = -1;
        int tokens = 0;
        int promptTokens = 0;
        long evalNanos = 0;
        StringBuilder text = new StringBuilder();

        HttpResponse<Stream<String>> response = http.send(request,
                HttpResponse.BodyHandlers.ofLines());
        if (response.statusCode() != 200) {
            String detail = response.body().limit(2).collect(Collectors.joining(" "));
            throw new IOException("ollama returned " + response.statusCode() + ": " + detail);
        }
        try (Stream<String> lines = response.body()) {
            for (String line : (Iterable<String>) lines::iterator) {
                if (line.isBlank()) {
                    continue;
                }
                String piece = Fields.string(line, "response");
                if (piece != null && !piece.isEmpty()) {
                    if (firstToken < 0) {
                        firstToken = System.nanoTime();
                    }
                    text.append(piece);
                }
                if (line.contains("\"done\":true")) {
                    tokens = (int) Fields.number(line, "eval_count");
                    promptTokens = (int) Fields.number(line, "prompt_eval_count");
                    evalNanos = Fields.number(line, "eval_duration");
                }
            }
        }
        long end = System.nanoTime();
        double perSecond = evalNanos > 0 ? tokens / (evalNanos / 1e9) : 0;
        long ttft = firstToken < 0 ? -1 : (firstToken - start) / 1_000_000;
        return new Result(model, ttft, tokens, promptTokens, perSecond,
                (end - start) / 1_000_000, text.toString());
    }

    /** Model names the server has, one per line. Cheap check that it is up. */
    public String tags() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + "/api/tags"))
                .timeout(Duration.ofSeconds(10)).GET().build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("ollama returned " + response.statusCode());
        }
        return response.body();
    }

    private static String escape(String s) {
        StringBuilder out = new StringBuilder(s.length() + 16);
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> out.append(c);
            }
        }
        return out.toString();
    }
}
