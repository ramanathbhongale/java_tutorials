package io.learning.jvmai.ep02;

/**
 * The same tool again, for Spring AI.
 *
 * <p>Same method, same body, different annotation. Two tool registries, two
 * schemas, two places to keep in sync when the business rule changes.
 */
public final class SpringTools {

    @org.springframework.ai.tool.annotation.Tool(
            name = "warrantyDays",
            description = "How many days of warranty the current order has")
    public int warrantyDays() {
        return Warranty.DAYS;
    }
}
