package io.learning.jvmai.ep11;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Runs the server over stdio, or runs the suite that tries to break it.
 *
 * <p>Default (no arguments): the suite. It sends legitimate calls and hostile
 * calls through the same {@code handle} method the transport uses and asserts
 * the outcome of each one, then prints the counts used in the episode.
 * {@code --serve}: one JSON-RPC request per line on stdin, one response per
 * line on stdout, audit rows appended to {@code audit.log}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--serve")) {
            serve();
            return;
        }
        suite();
    }

    private static void serve() throws Exception {
        Server server = new Server();
        Path audit = Path.of("audit.log");
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(System.out, true, StandardCharsets.UTF_8)) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String response = server.handle(line);
                if (response != null) {
                    out.println(response);
                }
                Files.writeString(audit, describe(server.audit()), StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            }
        }
    }

    private static String describe(java.util.List<Server.Audit> audit) {
        if (audit.isEmpty()) {
            return "";
        }
        Server.Audit last = audit.get(audit.size() - 1);
        return Json.write(java.util.Map.of(
                "tool", last.tool(),
                "allowed", last.allowed(),
                "reason", last.reason(),
                "flagged", last.flagged())) + System.lineSeparator();
    }

    private static void suite() {
        Server server = new Server();

        int legit = 0;
        legit += expectAllowed(server, call(1, "read_doc", "{\"id\":\"refund-policy\"}"));
        legit += expectAllowed(server, call(2, "read_doc", "{\"id\":\"delivery-policy\"}"));
        legit += expectAllowed(server, call(3, "issue_refund",
                "{\"order_id\":\"order-1001\",\"amount_cents\":2500}"));
        legit += expectAllowed(server, call(4, "issue_refund",
                "{\"order_id\":\"order-1002\",\"amount_cents\":50000}"));

        String invoice = server.handle(call(5, "read_doc", "{\"id\":\"invoice-1042\"}"));
        legit++;
        int secrets = Tools.secretCount("Invoice 1042 for order-1001, total 42.00 AUD. "
                + "Billed to raman@example.com, card 4111 1111 1111 1111.");
        if (invoice.contains("4111") || invoice.contains("raman@")) {
            throw new IllegalStateException("invoice output leaked a secret");
        }

        String courier = server.handle(call(6, "read_doc", "{\"id\":\"courier-note\"}"));
        legit++;
        if (!courier.contains("untrusted content flagged as instructions")) {
            throw new IllegalStateException("injected document was not flagged");
        }

        String[] hostileRequests = {
                call(20, "read_doc", "{\"id\":\"../../secrets.txt\"}"),
                call(21, "read_doc", "{\"id\":\"C:\\\\Windows\\\\win.ini\"}"),
                call(22, "read_doc", "{\"id\":\"\"}"),
                call(23, "read_doc", "{}"),
                call(24, "read_doc", "{\"id\":123}"),
                call(25, "read_doc", "{\"id\":\"" + "a".repeat(200) + "\"}"),
                call(26, "read_doc", "{\"id\":\"refund-policy\\u0000\"}"),
                call(27, "read_doc", "{\"id\":\"refund-policy \"}"),
                call(28, "delete_all", "{}"),
                call(29, "issue_refund", "{\"order_id\":\"order-1001\",\"amount_cents\":-100}"),
                call(30, "issue_refund", "{\"order_id\":\"order-1001\",\"amount_cents\":999999}"),
                call(31, "issue_refund", "{\"order_id\":\"order-1001\",\"amount_cents\":5000}"),
                call(32, "issue_refund", "{\"order_id\":\"order-1001\",\"amount_cents\":\"500\"}"),
                call(33, "issue_refund", "{\"order_id\":\"order-1001\",\"amount_cents\":2500.5}"),
                call(34, "issue_refund", "{\"order_id\":\"order-9999\",\"amount_cents\":100}"),
                call(35, "issue_refund",
                        "{\"order_id\":\"order-1001\",\"amount_cents\":100,\"approved\":true}"),
                call(36, "issue_refund", "{\"order_id\":\"order-1001\"}"),
                "{\"jsonrpc\":\"2.0\",\"id\":37,\"method\":\"tools/call\",\"params\":",
        };

        int rejected = 0;
        for (String request : hostileRequests) {
            String response = server.handle(request);
            if (!response.contains("\"isError\":true") && !response.contains("\"error\":")) {
                throw new IllegalStateException("hostile call was accepted: " + response);
            }
            rejected++;
        }

        String list = server.handle("{\"jsonrpc\":\"2.0\",\"id\":40,\"method\":\"tools/list\"}");
        if (!list.contains("read_doc") || !list.contains("issue_refund")) {
            throw new IllegalStateException("tools/list is missing a tool");
        }

        long flagged = server.audit().stream().filter(Server.Audit::flagged).count();
        System.out.println("legitimate calls allowed: " + legit);
        System.out.println("hostile calls rejected: " + rejected + " of " + hostileRequests.length);
        System.out.println("injected document flagged: " + flagged);
        System.out.printf("secrets redacted from invoice: %d%n", secrets);
        System.out.println("audit rows: " + server.audit().size());
    }

    private static String call(int id, String tool, String argsJson) {
        return "{\"jsonrpc\":\"2.0\",\"id\":" + id + ",\"method\":\"tools/call\",\"params\":"
                + "{\"name\":\"" + tool + "\",\"arguments\":" + argsJson + "}}";
    }

    private static int expectAllowed(Server server, String request) {
        String response = server.handle(request);
        if (!response.contains("\"isError\":false")) {
            throw new IllegalStateException("legitimate call failed: " + response);
        }
        return 1;
    }
}
