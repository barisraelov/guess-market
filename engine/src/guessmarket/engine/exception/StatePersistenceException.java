package guessmarket.engine.exception;

/**
 * Saving or restoring a system state file (bonus feature) failed.
 */
public class StatePersistenceException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public StatePersistenceException(String message) {
        super(message);
    }

    public StatePersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
