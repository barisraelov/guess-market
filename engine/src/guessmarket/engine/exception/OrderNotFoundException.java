package guessmarket.engine.exception;

/**
 * Raised when an order cannot be cancelled because it is not resting in the book any more,
 * or because it belongs to somebody else.
 */
public class OrderNotFoundException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public OrderNotFoundException(long orderId, int eventId, String reason) {
        super("Order " + orderId + " cannot be cancelled in event " + eventId + ": " + reason + ".");
    }
}
