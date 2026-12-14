package io.learning.jvmai.ep02;

import dev.langchain4j.service.AiServices;

/**
 * LangChain4j wiring: a library. You build the assistant, you own the lifecycle.
 *
 * <p>The typed interface is the point. AiServices generates an implementation,
 * so the service layer calls a method and never sees a prompt string.
 */
final class LangChain4jAssistant implements Assistant {

    private final Port port;

    interface Port {
        String ask(String question);
    }

    LangChain4jAssistant() {
        this.port = AiServices.builder(Port.class)
                .chatModel(new ScriptedLangChainModel())
                .tools(new LangChainTools())
                .build();
    }

    @Override
    public String ask(String question) {
        return port.ask(question);
    }
}
