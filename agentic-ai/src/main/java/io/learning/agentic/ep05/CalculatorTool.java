package io.learning.agentic.ep05;

/** A tool whose contract is the schema. Arguments are validated, never trusted. */
public final class CalculatorTool {

    @Tool("Adds two integers together. Returns the sum. Both inputs must be in the range -1000 to 1000.")
    public int add(@P("first integer") int a, @P("second integer") int b) {
        if (a < -1000 || a > 1000 || b < -1000 || b > 1000) {
            throw new IllegalArgumentException("inputs must be within -1000..1000, got " + a + " and " + b);
        }
        return a + b;
    }
}
