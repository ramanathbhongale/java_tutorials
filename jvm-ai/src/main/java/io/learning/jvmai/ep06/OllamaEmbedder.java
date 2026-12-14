package io.learning.jvmai.ep06;

import io.learning.jvmai.ep04.Embedder;
import io.learning.jvmai.ep04.Vector;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Embeddings from a model running on this machine, over Ollama's HTTP API.
 *
 * <p>No SDK: it is a POST with two fields and an array of numbers back. The
 * dimension is discovered once, in the constructor, because the index contract
 * from episode four wants it before the first document arrives.
 */
public final class OllamaEmbedder implements Embedder {

    private final String model;
    private final int dimension;
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .build();

    public OllamaEmbedder(String model) {
        this.model = model;
        this.dimension = embedRaw("dimension probe").length;
    }

    @Override
    public int dimensions() {
        return dimension;
    }

    @Override
    public double[] embed(String text) {
        return Vector.unit(embedRaw(text));
    }

    private double[] embedRaw(String text) {
        String body = "{\"model\":\"" + model + "\",\"input\":\"" + escape(text) + "\"}";
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:11434/api/embed"))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IllegalStateException("ollama " + response.statusCode() + ": " + response.body());
            }
            return parseFirstEmbedding(response.body());
        } catch (java.io.IOException failure) {
            throw new IllegalStateException(
                    "ollama is not answering on localhost:11434, start it with: ollama serve", failure);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while embedding", interrupted);
        }
    }

    /** The response is {"embeddings":[[0.1,0.2,...]]}; the numbers are all we need. */
    static double[] parseFirstEmbedding(String json) {
        int start = json.indexOf("\"embeddings\":[[");
        if (start < 0) {
            throw new IllegalStateException("no embeddings in response: " + json);
        }
        start = json.indexOf("[[", start) + 2;
        int end = json.indexOf("]]", start);
        if (end < 0) {
            throw new IllegalStateException("unterminated embedding array");
        }
        List<Double> values = new ArrayList<>();
        for (String number : json.substring(start, end).split(",")) {
            values.add(Double.parseDouble(number.trim()));
        }
        double[] vector = new double[values.size()];
        for (int i = 0; i < vector.length; i++) {
            vector[i] = values.get(i);
        }
        return vector;
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}
