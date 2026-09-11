package guessmarket.engine.exception;

/**
 * Raised when somebody other than the market maker tries to open or close an event.
 */
public class NotMarketMakerException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public NotMarketMakerException(String userName, int eventId, String eventName, String marketMakerName, String action) {
        super("\"" + userName + "\" cannot " + action + " event " + eventId + " (\"" + eventName
                + "\"): only its market maker, \"" + marketMakerName + "\", may do that.");
    }
}
