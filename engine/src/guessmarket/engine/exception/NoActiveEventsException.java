package guessmarket.engine.exception;

/**
 * An operation needs an active event to work on, but every loaded event has been closed.
 */
public class NoActiveEventsException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public NoActiveEventsException() {
        super("There are no active events at the moment - every loaded event has already been closed. "
                + "Please load a system details file with open events in order to continue trading.");
    }
}
