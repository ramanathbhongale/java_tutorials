package io.learning.agentic.ep20;

import java.util.List;
import java.util.Map;

/**
 * Defence in depth, with the gate at the irreversible action. Approving a
 * summary is not approving the action, so the gate shows the exact arguments.
 */
public final class ApprovalGate {

    public record Request(String action, Map<String, String> arguments, boolean irreversible) {

        public Request {
            arguments = Map.copyOf(arguments);
        }
    }

    public record Decision(boolean allowed, String reason) {
    }

    /** Answers on behalf of a human. In production this is a queue, not a lambda. */
    public interface Approver {
        boolean approve(Request request);
    }

    private final List<String> allowedActions;
    private final Approver approver;

    public ApprovalGate(List<String> allowedActions, Approver approver) {
        this.allowedActions = List.copyOf(allowedActions);
        this.approver = approver;
    }

    public Decision check(Request request) {
        if (!allowedActions.contains(request.action())) {
            return new Decision(false, "action not on the allow-list: " + request.action());
        }
        if (request.irreversible() && !approver.approve(request)) {
            return new Decision(false, "human declined " + request.action());
        }
        return new Decision(true, "allowed " + request.action());
    }
}
