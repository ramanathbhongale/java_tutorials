package io.learning.jvmai.ep02;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;

import java.util.List;

/**
 * The same scripted model, written against Spring AI's abstraction.
 *
 * <p>Different base interface, different message types, different response
 * wrapper. A test double cannot be shared between the two frameworks.
 */
final class ScriptedSpringModel implements ChatModel {

    private static final AssistantMessage TOOL_CALL = AssistantMessage.builder()
            .content("")
            .toolCalls(List.of(new AssistantMessage.ToolCall(
                    "call-1", "function", "warrantyDays", "{}")))
            .build();

    /** A custom model must advertise tool support, or the loop never starts. */
    @Override
    public ChatOptions getOptions() {
        return ToolCallingChatOptions.builder().build();
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        boolean toolAlreadyRan = prompt.getInstructions().stream()
                .anyMatch(message -> message instanceof ToolResponseMessage);

        AssistantMessage message = toolAlreadyRan
                ? new AssistantMessage("The current order has " + Warranty.DAYS + " days of warranty.")
                : TOOL_CALL;

        return new ChatResponse(List.of(new Generation(message)));
    }
}
