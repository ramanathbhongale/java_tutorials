package demo;

public class Checkout {

    static double fee(Payment payment) {
        return switch (payment) {
            case Card card -> 0.02;
            case Upi upi -> 0.0;
            default -> throw new IllegalStateException(
                    "Unknown payment type: " + payment.getClass().getSimpleName());
        };
    }

    public static void main(String[] args) {
        Payment[] payments = {
                new Card("4111 1111 1111 1111"),
                new Upi("raman@bank"),
                new Wallet("wallet-42")
        };

        for (Payment payment : payments) {
            System.out.printf("%-7s fee = %.2f%n",
                    payment.getClass().getSimpleName(), fee(payment));
        }
    }
}
