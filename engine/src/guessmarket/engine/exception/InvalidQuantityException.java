package guessmarket.engine.exception;

/**
 * A purchase asked for a share quantity the system cannot honour.
 */
public class InvalidQuantityException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    private final long requestedQuantity;

    public InvalidQuantityException(long requestedQuantity, String reason) {
        super("Cannot buy " + requestedQuantity + " shares: " + reason + ".");
        this.requestedQuantity = requestedQuantity;
    }

    public long getRequestedQuantity() {
        return requestedQuantity;
    }
}
