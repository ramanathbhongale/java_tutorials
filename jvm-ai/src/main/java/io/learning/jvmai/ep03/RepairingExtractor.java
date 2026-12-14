package io.learning.jvmai.ep03;

/**
 * One attempt, then one repair, then fail.
 *
 * <p>The repair sends the parse error back to the model word for word. That is
 * the whole trick: the model cannot fix what it cannot see, and a blind retry
 * of the same prompt usually returns the same broken shape. A second failure
 * is thrown, because a third attempt hides a real schema problem behind latency.
 */
final class RepairingExtractor {

    private final Model model;

    RepairingExtractor(Model model) {
        this.model = model;
    }

    Invoice extract(String prompt) {
        String first = model.reply(prompt);
        try {
            return Invoice.parse(first);
        } catch (IllegalArgumentException rejected) {
            String repair = prompt
                    + "\n\nYour previous reply was rejected: " + rejected.getMessage()
                    + "\nReply again with a single flat JSON object and no other text.";
            return Invoice.parse(model.reply(repair));
        }
    }
}
