package demo;

public interface Listener {

    String name();

    void onOrderPlaced(OrderPlaced order) throws InterruptedException;
}
