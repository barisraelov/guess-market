package guessmarket.engine.exception;

/**
 * Raised when a market maker cannot afford to open his own event.
 *
 * <p>This is the one place where the system refuses a payment outright rather than allowing
 * an overdraft. Opening an event is not a trade: it is the act of funding the event account
 * that every later payout comes out of, so it either happens in full or not at all.</p>
 */
public class InsufficientFundsException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public InsufficientFundsException(String userName, long requiredCents, long availableCents, String purpose) {
        super("\"" + userName + "\" cannot " + purpose + ": it costs " + requiredCents
                + " cents and the account holds " + availableCents + " cents.");
    }
}
