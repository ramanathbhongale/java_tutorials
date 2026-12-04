package demo;

import java.util.ArrayList;
import java.util.List;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        List<Listener> listeners = Listeners.standard();
        List<OrderPlaced> orders = orders(6);

        OrderBus.Result inline = OrderBus.inline(listeners, orders);
        if (args.length > 0 && args[0].equals("inline")) {
            OrderBus.print(inline);
            return;
        }
        OrderBus.Result virtual = OrderBus.virtual(listeners, orders);

        OrderBus.print(inline);
        System.out.println();
        OrderBus.print(virtual);
        System.out.println();
        System.out.printf("publish() %.0f ms became %.0f ms.%n",
                (double) inline.slowestPublishMs(), (double) virtual.slowestPublishMs());
    }

    static List<OrderPlaced> orders(int count) {
        List<OrderPlaced> orders = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            orders.add(new OrderPlaced(i + 1, "SKU-" + (1000 + i)));
        }
        return List.copyOf(orders);
    }
}
