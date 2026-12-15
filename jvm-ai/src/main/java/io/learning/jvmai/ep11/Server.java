package io.learning.jvmai.ep11;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JSON-RPC over a line of text: the MCP surface for two tools.
 *
 * <p>Three methods are enough to be useful: initialize, tools/list and
 * tools/call. Every call is decided by {@link Tools} before anything runs, and
 * every decision is appended to the audit list, allowed or not.
 */
public final class Server {

    public record Audit(String tool, boolean allowed, String reason, boolean flagged) {
    }

    private final List<Audit> audit = new ArrayList<>();

    public List<Audit> audit() {
        return audit;
    }

    /** One request line in, one response line out. Returns null for notifications. */
    public String handle(String line) {
        Map<String, Object> request;
        try {
            request = Json.object(line);
        } catch (RuntimeException e) {
            return error(null, -32700, "parse error: " + e.getMessage());
        }
        Object id = request.get("id");
        Object methodValue = request.get("method");
        if (!(methodValue instanceof String method)) {
            return error(id, -32600, "missing method");
        }
        if (method.startsWith("notifications/")) {
            return null;
        }
        return switch (method) {
            case "initialize" -> ok(id, Map.of(
                    "protocolVersion", "2025-06-18",
                    "capabilities", Map.of("tools", Map.of()),
                    "serverInfo", Map.of("name", "jvm-ai-ep11", "version", "1.0")));
            case "tools/list" -> ok(id, Map.of("tools", toolList()));
            case "tools/call" -> call(id, request);
            default -> error(id, -32601, "method not found: " + method);
        };
    }

    private String call(Object id, Map<String, Object> request) {
        Object paramsValue = request.get("params");
        if (!(paramsValue instanceof Map<?, ?> params)) {
            return error(id, -32602, "params must be an object");
        }
        Object nameValue = params.get("name");
        if (!(nameValue instanceof String tool)) {
            return error(id, -32602, "params.name must be a string");
        }
        Map<String, Object> args = null;
        Object argsValue = params.get("arguments");
        if (argsValue instanceof Map<?, ?> map) {
            args = new LinkedHashMap<>();
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                args.put(String.valueOf(entry.getKey()), entry.getValue());
            }
        } else if (argsValue != null) {
            return error(id, -32602, "arguments must be an object");
        }

        Tools.Decision decision = Tools.call(tool, args);
        audit.add(new Audit(tool, decision.allowed(), decision.reason(), decision.flagged()));

        String text = decision.allowed()
                ? decision.text()
                : "rejected: " + decision.reason();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("content", List.of(Map.of("type", "text", "text", text)));
        result.put("isError", !decision.allowed());
        return ok(id, result);
    }

    private static List<Map<String, Object>> toolList() {
        List<Map<String, Object>> tools = new ArrayList<>();
        tools.add(Map.of(
                "name", "read_doc",
                "description", "Read a policy or invoice document by id from the allow-list.",
                "inputSchema", Map.of(
                        "type", "object",
                        "properties", Map.of("id", Map.of("type", "string")),
                        "required", List.of("id"),
                        "additionalProperties", false)));
        tools.add(Map.of(
                "name", "issue_refund",
                "description", "Refund part of an order. Capped at 50000 cents.",
                "inputSchema", Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "order_id", Map.of("type", "string"),
                                "amount_cents", Map.of("type", "integer", "minimum", 1)),
                        "required", List.of("order_id", "amount_cents"),
                        "additionalProperties", false)));
        return tools;
    }

    private static String ok(Object id, Object result) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("jsonrpc", "2.0");
        out.put("id", id);
        out.put("result", result);
        return Json.write(out);
    }

    private static String error(Object id, int code, String message) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("jsonrpc", "2.0");
        out.put("id", id);
        out.put("error", Map.of("code", code, "message", message));
        return Json.write(out);
    }
}
