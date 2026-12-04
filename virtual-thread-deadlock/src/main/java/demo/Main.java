package demo;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        Transfer.Result opposite = Transfer.oppositeOrder(new Account(1, 100), new Account(2, 100), 100);
        Transfer.print(opposite);
        if (args.length > 0 && args[0].equals("opposite")) {
            return;
        }
        System.out.println();
        Transfer.Result ordered = Transfer.orderedById(new Account(1, 100), new Account(2, 100), 100);
        Transfer.print(ordered);
        System.out.println();
        System.out.printf("opposite order: %d stuck, detector saw nothing.%n", opposite.stuck());
    }
}
