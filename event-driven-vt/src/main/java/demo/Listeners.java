package demo;

import java.util.List;

public final class Listeners {

    private Listeners() {
    }

    public static List<Listener> standard() {
        return List.of(
                blocking("email-receipt", 300),
                blocking("warehouse-reserve", 500),
                blocking("analytics", 120));
    }

    public static long totalBlockingMs() {
        return 920;
    }

    private static Listener blocking(String name, long blockingMs) {
        return new Listener() {
            @Override
            public String name() {
                return name;
            }

            @Override
            public void onOrderPlaced(OrderPlaced order) throws InterruptedException {
                Thread.sleep(blockingMs);
            }
        };
    }
}
