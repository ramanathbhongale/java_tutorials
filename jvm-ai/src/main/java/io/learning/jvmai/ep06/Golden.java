package io.learning.jvmai.ep06;

import java.util.List;

/** The corpus and the questions with a known right answer. Ten is enough to fail loudly. */
public final class Golden {

    public record Doc(String id, String text) {
    }

    public record Question(String text, String expected) {
    }

    private Golden() {
    }

    public static final List<Doc> DOCS = List.of(
            new Doc("refund-policy",
                    "Refunds are issued within fourteen days of the return scan, to the original payment card."),
            new Doc("refund-exceptions",
                    "Customised items and gift cards are not refundable. Sale items are refundable within seven days."),
            new Doc("shipping-domestic",
                    "Domestic shipping takes two business days and includes tracking from the depot."),
            new Doc("shipping-international",
                    "International parcels take eight to twelve business days and may attract customs duty."),
            new Doc("warranty",
                    "Manufacturing defects are covered for two years from the invoice date."),
            new Doc("accounts-merge",
                    "Two accounts on the same email address can be merged by support, keeping the older order history."),
            new Doc("password-reset",
                    "A password reset link is valid for thirty minutes and can be used once."),
            new Doc("api-keys",
                    "API keys are scoped per environment and rotate every ninety days without downtime."),
            new Doc("invoicing",
                    "Invoices are issued on the first business day of the month and include GST where applicable."),
            new Doc("cancellation",
                    "An order can be cancelled until it is picked in the warehouse, after which it must be returned."),
            new Doc("data-export",
                    "Account data can be exported as CSV, and the archive is emailed within twenty four hours."),
            new Doc("support-hours",
                    "Support answers from nine to five on weekdays, Sydney time."));

    public static final List<Question> QUESTIONS = List.of(
            new Question("How long do I have to send something back?", "refund-policy"),
            new Question("Can I get money back for a custom item?", "refund-exceptions"),
            new Question("When will my parcel arrive from overseas?", "shipping-international"),
            new Question("How many days does delivery take inside the country?", "shipping-domestic"),
            new Question("My device broke after a year, is it covered?", "warranty"),
            new Question("I have two logins with the same email address", "accounts-merge"),
            new Question("How long does the reset email stay valid?", "password-reset"),
            new Question("How often do the keys change?", "api-keys"),
            new Question("When is the bill generated?", "invoicing"),
            new Question("Until when can I stop an order?", "cancellation"));
}
