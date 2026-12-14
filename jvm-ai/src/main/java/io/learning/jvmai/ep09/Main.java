package io.learning.jvmai.ep09;

import io.learning.jvmai.ep08.OllamaChat;
import io.learning.jvmai.ep08.OllamaChat.Result;

import java.util.ArrayList;
import java.util.List;

/**
 * CPU against GPU offload, through the same client and the same prompt.
 *
 * <p>On a laptop with an integrated GPU the two paths share one memory bus, so
 * the hypothesis is that offload buys nothing. The table decides. Each cell is
 * the median of three runs after a warm-up, because the first run pays for the
 * weight copy and that is the number we are testing.
 */
public final class Main {

    private static final String PROMPT =
            "Explain in 200 words why a Java record cannot extend a class.";

    public static void main(String[] args) throws Exception {
        String base = System.getenv().getOrDefault("OLLAMA_URL", "http://127.0.0.1:11434");
        OllamaChat chat = new OllamaChat(base);
        chat.tags();

        System.out.println("model | size GB | mode | median tok/s | GB/s");
        for (String model : new String[]{"qwen2.5:3b", "qwen2.5-coder:7b"}) {
            double sizeGb = sizeGb(model);
            double gpu = measure(chat, model, -1);
            double cpu = measure(chat, model, 0);
            System.out.printf("%s | %.1f | vulkan | %.1f | %.1f%n", model, sizeGb, gpu, gpu * sizeGb);
            System.out.printf("%s | %.1f | cpu    | %.1f | %.1f%n", model, sizeGb, cpu, cpu * sizeGb);
            if (gpu > cpu * 1.05) {
                System.out.println("  vulkan wins by more than five percent on this machine");
            } else {
                System.out.println("  no gain from offload: shared memory, same bandwidth");
            }
        }
    }

    private static double measure(OllamaChat chat, String model, int numGpu) throws Exception {
        chat.generate(model, "Say ready.", 5, numGpu);
        List<Double> speeds = new ArrayList<>();
        for (int run = 0; run < 3; run++) {
            Result r = chat.generate(model, PROMPT, 200, numGpu);
            speeds.add(r.tokensPerSecond());
        }
        speeds.sort(null);
        return speeds.get(1);
    }

    private static double sizeGb(String model) {
        return switch (model) {
            case "qwen2.5:3b" -> 1.9;
            case "qwen2.5-coder:7b" -> 4.7;
            default -> throw new IllegalArgumentException("unknown model size: " + model);
        };
    }
}
