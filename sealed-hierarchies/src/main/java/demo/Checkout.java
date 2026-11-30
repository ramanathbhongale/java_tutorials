package demo;

public class Checkout {

    static double fee(Payment payment) {
        return switch (payment) {
            case Visa visa -> 0.02;
            case Mastercard mastercard -> 0.02;
            case Upi upi -> 0.0;
        };
    }

    public static void main(String[] args) {
        Payment[] payments = {
                new Visa("4111 1111 1111 1111"),
                new Mastercard("5500 0000 0000 0004"),
                new Upi("raman@bank")
        };

        for (Payment payment : payments) {
            System.out.printf("%-11s fee = %.2f%n",
                    payment.getClass().getSimpleName(), fee(payment));
        }
    }
}
