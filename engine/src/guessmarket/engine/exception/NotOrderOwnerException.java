package guessmarket.engine.exception;

/**
 * Raised when a user tries to cancel an order that is still resting but belongs to
 * somebody else.
 */
public class NotOrderOwnerException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public NotOrderOwnerException(long orderId, int eventId, String ownerName, String actorName) {
        super("\"" + actorName + "\" cannot cancel order " + orderId + " in event " + eventId
                + ": it belongs to \"" + ownerName + "\".");
    }
}
