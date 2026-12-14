package io.learning.jvmai.ep02;

/**
 * The same tool, declared for LangChain4j.
 *
 * <p>The annotation is {@code dev.langchain4j.agent.tool.Tool}. Spring AI has a
 * different one in a different package, with a different set of attributes.
 * That is the whole cost of holding both: two of everything.
 */
public final class LangChainTools {

    @dev.langchain4j.agent.tool.Tool(
            name = "warrantyDays",
            value = "How many days of warranty the current order has")
    public int warrantyDays() {
        return Warranty.DAYS;
    }
}
