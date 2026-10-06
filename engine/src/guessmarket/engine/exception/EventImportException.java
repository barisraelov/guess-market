package guessmarket.engine.exception;

/**
 * Raised when an uploaded events file cannot be used.
 */
public class EventImportException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public EventImportException(String message) {
        super(message);
    }

    public EventImportException(String message, Throwable cause) {
        super(message, cause);
    }
}
