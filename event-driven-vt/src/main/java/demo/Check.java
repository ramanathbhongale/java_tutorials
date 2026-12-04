package demo;

import java.util.List;

public final class Check {

    private Check() {
    }

    public static void main(String[] args) throws Exception {
        List<Listener> listeners = Listeners.standard();
        List<OrderPlaced> orders = Main.orders(6);

        OrderBus.Result inline = OrderBus.inline(listeners, orders);
        OrderBus.Result virtual = OrderBus.virtual(listeners, orders);

        int expected = orders.size() * listeners.size();
        if (inline.handled() != expected || virtual.handled() != expected) {
            throw new AssertionError("both runs must handle " + expected + " listener calls");
        }
        if (inline.slowestPublishMs() < 800) {
            throw new AssertionError("inline publish should wait for every listener, got "
                    + inline.slowestPublishMs() + " ms");
        }
        if (virtual.slowestPublishMs() >= 60) {
            throw new AssertionError("virtual publish should return at once, got "
                    + virtual.slowestPublishMs() + " ms");
        }
        if (virtual.elapsedMs() >= inline.elapsedMs() / 4) {
            throw new AssertionError("virtual run should finish in under a quarter of the time: "
                    + virtual.elapsedMs() + " ms vs " + inline.elapsedMs() + " ms");
        }

        System.out.println("CHECK OK: same " + expected + " listener calls, "
                + inline.slowestPublishMs() + " ms publish became " + virtual.slowestPublishMs() + " ms");
    }
}
