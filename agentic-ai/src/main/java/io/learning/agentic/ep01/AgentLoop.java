package io.learning.agentic.ep01;

import java.util.List;

/**
 * The smallest honest agent loop.
 *
 * <p>The model does not decide when to stop. It returns a reply; the loop
 * decides whether that reply is final and whether the budget allows another
 * step. Termination is a property of this class, not of the model.
 */
public final class AgentLoop {

    /** What the model returns: either a final answer, or a tool call to run. */
    public sealed interface Step permits Final, ToolCall {}

    public record Final(String answer) implements Step {}

    public record ToolCall(String tool, String input) implements Step {}

    /** The model port. Implemented by a real provider in later episodes. */
    public interface Model {
        Step next(List<String> history);
    }

    /** The tool port. Later episodes add authorisation and a sandbox. */
    public interface Tool {
        String name();

        String run(String input);
    }

    public record Run(List<String> steps, String answer, boolean stoppedByBudget) {}

    private final Model model;
    private final List<Tool> tools;
    private final int maxSteps;

    public AgentLoop(Model model, List<Tool> tools, int maxSteps) {
        if (maxSteps < 1) {
            throw new IllegalArgumentException("maxSteps must be at least 1");
        }
        this.model = model;
        this.tools = List.copyOf(tools);
        this.maxSteps = maxSteps;
    }

    /**
     * Runs the loop. The budget is checked before every model call, so a model
     * that never returns Final cannot run forever.
     */
    public Run run(String task) {
        var history = new java.util.ArrayList<String>();
        history.add("task: " + task);

        for (int i = 0; i < maxSteps; i++) {
            Step step = model.next(List.copyOf(history));

            if (step instanceof Final done) {
                return new Run(List.copyOf(history), done.answer(), false);
            }

            var call = (ToolCall) step;
            String result = dispatch(call);
            history.add("call: " + call.tool() + "(" + call.input() + ")");
            history.add("result: " + result);
        }

        return new Run(List.copyOf(history), null, true);
    }

    private String dispatch(ToolCall call) {
        for (Tool tool : tools) {
            if (tool.name().equals(call.tool())) {
                return tool.run(call.input());
            }
        }
        // An unknown tool is data for the model, not an exception for the caller.
        return "error: unknown tool " + call.tool();
    }
}
