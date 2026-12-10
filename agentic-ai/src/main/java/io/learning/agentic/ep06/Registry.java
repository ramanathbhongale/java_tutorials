package io.learning.agentic.ep06;

import java.util.List;

/**
 * Few coarse tools beat many fine ones: every tool is a branch the model must
 * choose, and each branch is a failure point with its own blast radius.
 */
public final class Registry {

    private final List<Tool> tools;

    public Registry(List<Tool> tools) {
        this.tools = List.copyOf(tools);
    }

    public List<Tool.Reader> readers() {
        return tools.stream().filter(Tool.Reader.class::isInstance)
                .map(Tool.Reader.class::cast).toList();
    }

    public List<Tool.Writer> writers() {
        return tools.stream().filter(Tool.Writer.class::isInstance)
                .map(Tool.Writer.class::cast).toList();
    }

    public List<String> schema() {
        return tools.stream().map(Tool::name).sorted().toList();
    }

    public Tool.Writer writer(String name) {
        return writers().stream()
                .filter(w -> w.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("no writer tool " + name));
    }
}
