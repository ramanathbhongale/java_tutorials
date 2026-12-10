package io.learning.agentic.ep13;

import io.learning.agentic.ep06.Tool;
import java.util.ArrayList;
import java.util.List;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep13.Main */
public final class Main {

    public static void main(String[] args) {
        successfulCallRecordsOneSpan();
        failedCallRecordsTheErrorWithoutLeakingInput();
        System.out.println("ep13 self-check passed");
    }

    private static void successfulCallRecordsOneSpan() {
        var spans = new ArrayList<Span>();
        Tracer tracer = new Tracer() {
            @Override
            public void record(Span span) {
                spans.add(span);
            }

            @Override
            public List<Span> spans() {
                return List.copyOf(spans);
            }
        };
        Tool.Reader search = new Tool.Reader() {
            @Override
            public String name() {
                return "search";
            }

            @Override
            public String run(String input) {
                return "3 hits";
            }
        };

        new TracedTool(search, tracer).run("retries");

        assert spans.size() == 1 : "one step, one span";
        assert spans.get(0).attributes().get("outcome").equals("ok") : spans.get(0);
        assert spans.get(0).attributes().get("size").equals("6") : spans.get(0);
    }

    private static void failedCallRecordsTheErrorWithoutLeakingInput() {
        var spans = new ArrayList<Span>();
        Tracer tracer = new Tracer() {
            @Override
            public void record(Span span) {
                spans.add(span);
            }

            @Override
            public List<Span> spans() {
                return List.copyOf(spans);
            }
        };
        Tool.Reader broken = new Tool.Reader() {
            @Override
            public String name() {
                return "lookup";
            }

            @Override
            public String run(String input) {
                throw new IllegalStateException("down");
            }
        };

        try {
            new TracedTool(broken, tracer).run("customer-42");
        } catch (IllegalStateException expected) {
            // the caller still sees the failure
        }

        var span = spans.get(0);
        assert span.attributes().get("outcome").equals("error");
        assert !span.attributes().containsValue("customer-42") : "spans must not carry raw input";
    }

    private Main() {
    }
}
