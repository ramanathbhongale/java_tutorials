package demo;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        QuoteService.Result manual = QuoteService.manual();
        QuoteService.print(manual);
        if (args.length > 0 && args[0].equals("manual")) {
            return;
        }
        System.out.println();
        QuoteService.Result structured = QuoteService.structured();
        QuoteService.print(structured);
        System.out.println();
        System.out.printf("quote %d of 105. %d task(s) left running.%n",
                manual.total(), manual.leaked());
    }
}
