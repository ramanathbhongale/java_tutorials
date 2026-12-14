package io.learning.jvmai.ep02;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;

import java.util.List;

/**
 * A model that asks for the tool once, then answers. No key, no network, no bill.
 *
 * <p>Scripted models are how a tool-calling test stays deterministic. The same
 * pattern works against a recorded response from a hosted provider.
 */
final class ScriptedLangChainModel implements ChatModel {

    private static final ToolExecutionRequest ASK_FOR_WARRANTY = ToolExecutionRequest.builder()
            .id("call-1")
            .name("warrantyDays")
            .arguments("{}")
            .build();

    @Override
    public ChatResponse doChat(ChatRequest request) {
        boolean toolAlreadyRan = request.messages().stream()
                .anyMatch(message -> message instanceof ToolExecutionResultMessage);

        AiMessage message = toolAlreadyRan
                ? AiMessage.from("The current order has " + Warranty.DAYS + " days of warranty.")
                : AiMessage.builder().toolExecutionRequests(List.of(ASK_FOR_WARRANTY)).build();

        return ChatResponse.builder().aiMessage(message).build();
    }
}
