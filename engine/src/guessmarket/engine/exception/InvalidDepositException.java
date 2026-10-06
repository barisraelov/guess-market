package guessmarket.engine.exception;

/**
 * Raised when a deposit amount is not a positive number of cents, or would overflow.
 */
public class InvalidDepositException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public InvalidDepositException(long amountCents) {
        super("Deposit amount must be a positive number of cents, not " + amountCents + ".");
    }

    public InvalidDepositException(String message, Throwable cause) {
        super(message, cause);
    }
}
