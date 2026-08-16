package guessmarket.engine.exception;

/**
 * A request referred to an event that is not present in the loaded system.
 */
public class EventNotFoundException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    private final int eventId;

    public EventNotFoundException(int eventId) {
        super("No event with id " + eventId + " exists in the currently loaded system.");
        this.eventId = eventId;
    }

    public int getEventId() {
        return eventId;
    }
}
