package io.learning.jvmai.ep02;

import org.springframework.ai.chat.client.ChatClient;

/**
 * Spring AI wiring: a container. The client is a bean, and the chat call is a
 * fluent request, not a typed method.
 *
 * <p>Per the Spring AI 2.x reference, {@code ChatClient} registers the tool loop
 * itself; the tool is passed on the request, not built into a typed interface.
 */
final class SpringAiAssistant implements Assistant {

    private final ChatClient client;

    SpringAiAssistant() {
        this.client = ChatClient.create(new ScriptedSpringModel());
    }

    @Override
    public String ask(String question) {
        return client.prompt().user(question).tools(new SpringTools()).call().content();
    }
}
