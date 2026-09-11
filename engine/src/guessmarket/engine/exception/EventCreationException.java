package guessmarket.engine.exception;

/**
 * The values supplied when creating an event from the UI cannot be used.
 */
public class EventCreationException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public EventCreationException(String reason) {
        super("The event could not be created: " + reason + ".");
    }
}
