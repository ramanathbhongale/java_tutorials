package demo;

public final class Check {

    private Check() {
    }

    public static void main(String[] args) throws Exception {
        QuoteService.Result manual = QuoteService.manual();
        QuoteService.Result structured = QuoteService.structured();

        if (!manual.error().contains("shipping offline")) {
            throw new AssertionError("manual run should swallow the shipping failure, got " + manual.error());
        }
        if (manual.total() != 70) {
            throw new AssertionError("manual run should return the partial quote 70, got " + manual.total());
        }
        if (manual.leaked() < 1) {
            throw new AssertionError("manual run should leave a task running, got " + manual.leaked());
        }
        if (manual.cancelled() != 0) {
            throw new AssertionError("manual run never cancels siblings, got " + manual.cancelled());
        }
        if (!structured.error().contains("shipping offline")) {
            throw new AssertionError("scope should surface the failure, got " + structured.error());
        }
        if (structured.cancelled() < 2) {
            throw new AssertionError("scope should cancel the siblings, got " + structured.cancelled());
        }
        if (structured.leaked() != 0) {
            throw new AssertionError("scope should leave nothing running, got " + structured.leaked());
        }
        if (structured.elapsedMs() >= manual.elapsedMs()) {
            throw new AssertionError("scope should fail fast: " + structured.elapsedMs()
                    + " ms vs " + manual.elapsedMs() + " ms");
        }

        System.out.println("CHECK OK: manual quote " + manual.total() + " with "
                + manual.leaked() + " leak; scope cancelled " + structured.cancelled()
                + " siblings and leaked 0");
    }
}
