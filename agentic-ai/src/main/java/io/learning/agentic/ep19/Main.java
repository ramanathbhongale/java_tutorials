package io.learning.agentic.ep19;

/** Self-check: java -ea -cp target/classes io.learning.agentic.ep19.Main */
public final class Main {

    public static void main(String[] args) {
        removesEmailCardAndPhone();
        leavesOrdinaryProseAlone();
        System.out.println("ep19 self-check passed");
    }

    private static void removesEmailCardAndPhone() {
        String dirty = "mail ram@example.com card 4111 1111 1111 1111 phone +61 412345678";
        String clean = Redactor.redact(dirty);
        assert !clean.contains("ram@example.com") : clean;
        assert !clean.contains("4111") : clean;
        assert !clean.contains("412345678") : clean;
        assert clean.contains("[email]") && clean.contains("[card]") && clean.contains("[phone]") : clean;
        assert Redactor.looksClean(clean) : clean;
    }

    private static void leavesOrdinaryProseAlone() {
        String prose = "refund order o-9 because the card was declined twice";
        assert Redactor.redact(prose).equals(prose) : Redactor.redact(prose);
        assert Redactor.looksClean(prose);
    }

    private Main() {
    }
}
