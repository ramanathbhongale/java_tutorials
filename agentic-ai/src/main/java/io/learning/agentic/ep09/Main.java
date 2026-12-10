package io.learning.agentic.ep09;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep09.Main */
public final class Main {

    public static void main(String[] args) {
        quotesWithoutAnyModel();
        rejectsBadQuantity();
        System.out.println("ep09 self-check passed");
    }

    private static void quotesWithoutAnyModel() {
        var service = new OrderService(OrderService.bulkDiscount());
        assert service.quote(1, 1000) == 1000 : "no discount below ten";
        assert service.quote(10, 1000) == 9000 : "ten percent off at ten";
    }

    private static void rejectsBadQuantity() {
        try {
            new OrderService(OrderService.bulkDiscount()).quote(0, 1000);
            throw new AssertionError("zero quantity must be rejected in the domain");
        } catch (IllegalArgumentException expected) {
            assert expected.getMessage().contains("quantity");
        }
    }

    private Main() {
    }
}
