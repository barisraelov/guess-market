package guessmarket.engine.exception;

/**
 * Base type for every failure the engine reports to its callers.
 *
 * <p>These are unchecked on purpose: there are many of them and more will be added in the
 * next exercises, and forcing every UI layer to declare or catch each one individually
 * would couple the layers far too tightly. A caller that wants to handle everything
 * uniformly can catch this base type alone.</p>
 */
public class GuessMarketException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public GuessMarketException(String message) {
        super(message);
    }

    public GuessMarketException(String message, Throwable cause) {
        super(message, cause);
    }
}
