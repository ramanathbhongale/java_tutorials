package io.learning.jvmai.ep03;

import java.util.ArrayList;
import java.util.List;

/**
 * Self-check for episode 3. Runs with assertions on:
 * {@code java -ea -cp target/classes io.learning.jvmai.ep03.Main}
 *
 * <p>No network: a scripted model returns the broken shape once, so the repair
 * path is exercised deterministically rather than hoped for.
 */
public final class Main {

    private static final String PROMPT = "Extract the invoice as JSON.";
    private static final String BROKEN = "{\"id\": \"INV-7\", \"sku\": \"BOLT-3\", \"quantity\": 3,}";
    private static final String GOOD = "{\"id\": \"INV-7\", \"sku\": \"BOLT-3\", \"quantity\": 3}";

    public static void main(String[] args) {
        repairRunsOnceAndReturnsTheRecord();
        brokenTwiceFailsLoudly();
        recordRejectsAnImpossibleQuantity();
        System.out.println("ep03 self-check passed");
    }

    private static void repairRunsOnceAndReturnsTheRecord() {
        List<String> prompts = new ArrayList<>();
        Model model = prompt -> {
            prompts.add(prompt);
            return prompts.size() == 1 ? BROKEN : GOOD;
        };

        Invoice invoice = new RepairingExtractor(model).extract(PROMPT);

        assert invoice.id().equals("INV-7") : invoice;
        assert invoice.sku().equals("BOLT-3") : invoice;
        assert invoice.quantity() == 3 : invoice;
        assert prompts.size() == 2 : "expected one repair, got " + prompts.size();
        assert prompts.get(1).contains("trailing comma") : "error text must reach the model";
    }

    private static void brokenTwiceFailsLoudly() {
        Model alwaysBroken = prompt -> BROKEN;
        try {
            new RepairingExtractor(alwaysBroken).extract(PROMPT);
            throw new AssertionError("a second bad reply must not be returned");
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("trailing comma") : expected.getMessage();
        }
    }

    private static void recordRejectsAnImpossibleQuantity() {
        try {
            new Invoice("INV-7", "BOLT-3", 0);
            throw new AssertionError("quantity 0 must be rejected");
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("at least 1") : expected.getMessage();
        }
    }
}
