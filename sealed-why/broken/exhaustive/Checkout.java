package exhaustive;

/**
 * Expected to fail: Wallet is permitted, but this switch never handles it.
 */
public final class Checkout {

    public static double fee(Payment payment) {
        return switch (payment) {
            case Card card -> 0.02;
            case Upi upi -> 0.0;
        };
    }
}
