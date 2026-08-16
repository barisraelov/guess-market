package guessmarket.engine.exception;

/**
 * Trading in, or closing, an event that has already been decided.
 */
public class EventClosedException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    private final int eventId;

    public EventClosedException(int eventId, String eventName, String winningOptionName) {
        super("Event " + eventId + " (\"" + eventName + "\") is already closed - it was decided in favour of \""
                + winningOptionName + "\". Closed events can no longer be traded in or closed again.");
        this.eventId = eventId;
    }

    public int getEventId() {
        return eventId;
    }
}
