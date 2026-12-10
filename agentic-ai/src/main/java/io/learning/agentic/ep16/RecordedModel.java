package io.learning.agentic.ep16;

import java.util.List;
import java.util.Map;

/**
 * Record once, replay forever. A map from request hash to reply is enough for
 * the whole series, and a stale fixture fails loudly instead of passing silently.
 */
public final class RecordedModel {

    public record Reply(String tool, String arguments) {
    }

    private final Map<String, Reply> replies;

    public RecordedModel(Map<String, Reply> replies) {
        this.replies = Map.copyOf(replies);
    }

    public Reply next(String request) {
        Reply reply = replies.get(hash(request));
        if (reply == null) {
            throw new IllegalStateException(
                    "no fixture for this request; re-record, do not guess. hash=" + hash(request));
        }
        return reply;
    }

    /** Stable across runs, and visibly different when the prompt changes. */
    public static String hash(String request) {
        try {
            var digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] out = digest.digest(request.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            var sb = new StringBuilder();
            for (int i = 0; i < 8; i++) {
                sb.append(String.format("%02x", out[i]));
            }
            return sb.toString();
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    public static Map<String, Reply> fixture(List<String> requests, List<Reply> replies) {
        if (requests.size() != replies.size()) {
            throw new IllegalArgumentException("every request needs one reply");
        }
        var map = new java.util.HashMap<String, Reply>();
        for (int i = 0; i < requests.size(); i++) {
            map.put(hash(requests.get(i)), replies.get(i));
        }
        return map;
    }
}
