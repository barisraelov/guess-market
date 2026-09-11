package guessmarket.engine.exception;

/**
 * Raised when an order is submitted without a buy/sell side.
 *
 * <p>A missing side is not a trading decision the engine can guess. It must be rejected
 * before any order is created, otherwise the book can be left holding a nameless order.</p>
 */
public class InvalidSideException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public InvalidSideException() {
        super("An order must be a buy or a sell; a missing side is not allowed.");
    }
}
