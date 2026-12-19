import java.lang.ref.Cleaner;

public class Ep39 {
    static int legacyOpen;
    static int closeOpen;
    static int cleanerOpen;
    static int cleaned;

    static class FinalizedResource {
        FinalizedResource() {
            legacyOpen++;
        }

        @SuppressWarnings("removal")
        @Override
        protected void finalize() {
            legacyOpen--;
        }
    }

    static class CleanerResource implements AutoCloseable {
        static final Cleaner CLEANER = Cleaner.create();
        final Cleaner.Cleanable cleanable;

        CleanerResource() {
            closeOpen++;
            cleanerOpen++;
            cleanable = CLEANER.register(this, () -> {
                closeOpen--;
                cleanerOpen--;
                cleaned++;
            });
        }

        @Override
        public void close() {
            cleanable.clean();
        }
    }

    static void makeFallback() {
        new CleanerResource();
    }

    public static void main(String[] args) throws InterruptedException {
        new FinalizedResource();
        System.out.println("finalize-only: open=" + legacyOpen + " after use");

        try (CleanerResource r = new CleanerResource()) {
            // resource in use
        }
        System.out.println("try-with-resources: open=" + closeOpen + " at block exit");

        cleaned = 0;
        makeFallback();
        for (int i = 0; i < 100 && cleaned == 0; i++) {
            System.gc();
            Thread.sleep(10);
        }
        System.out.println("Cleaner fallback after GC: cleaned=" + (cleaned > 0)
            + ", open=" + cleanerOpen);
    }
}
