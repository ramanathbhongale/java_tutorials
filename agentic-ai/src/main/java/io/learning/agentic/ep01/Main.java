package io.learning.agentic.ep01;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Self-check for episode 1. Runs with assertions on:
 * {@code java -ea -cp target/classes io.learning.agentic.ep01.Main}
 */
public final class Main {

    public static void main(String[] args) {
        stopsWhenModelIsFinal();
        stopsAtBudgetWhenModelNeverFinishes();
        unknownToolIsData();
        System.out.println("ep01 self-check passed");
    }

    /** A scripted model: replays a fixed list of steps. */
    private static AgentLoop.Model scripted(Deque<AgentLoop.Step> steps, AgentLoop.Step fallback) {
        return history -> steps.isEmpty() ? fallback : steps.pop();
    }

    private static void stopsWhenModelIsFinal() {
        var steps = new ArrayDeque<AgentLoop.Step>();
        steps.add(new AgentLoop.ToolCall("clock", "now"));
        steps.add(new AgentLoop.Final("the time is 10:00"));

        var clock = new Tool("clock", "10:00");
        var loop = new AgentLoop(scripted(steps, new AgentLoop.Final("fallback")), List.of(clock), 5);
        var run = loop.run("what time is it");

        assert !run.stoppedByBudget() : "should have ended on a Final step";
        assert run.answer().equals("the time is 10:00") : run.answer();
        assert run.steps().size() == 3 : run.steps();
    }

    private static void stopsAtBudgetWhenModelNeverFinishes() {
        var forever = new AgentLoop.ToolCall("clock", "now");
        var clock = new Tool("clock", "10:00");
        var loop = new AgentLoop(scripted(new ArrayDeque<>(), forever), List.of(clock), 3);
        var run = loop.run("loop forever");

        assert run.stoppedByBudget() : "budget must stop a model that never finishes";
        assert run.answer() == null;
        assert run.steps().size() == 7 : "1 task + 3 tool calls + 3 results, got " + run.steps().size();
    }

    private static void unknownToolIsData() {
        var steps = new ArrayDeque<AgentLoop.Step>();
        steps.add(new AgentLoop.ToolCall("rm-rf", "/"));
        steps.add(new AgentLoop.Final("cannot do that"));

        var loop = new AgentLoop(scripted(steps, new AgentLoop.Final("fallback")), List.of(), 4);
        var run = loop.run("delete everything");

        assert run.steps().get(2).equals("result: error: unknown tool rm-rf") : run.steps();
    }

    /** A trivial tool with no arguments, enough for this episode. */
    private record Tool(String name, String value) implements AgentLoop.Tool {
        @Override
        public String run(String input) {
            return value;
        }
    }
}
