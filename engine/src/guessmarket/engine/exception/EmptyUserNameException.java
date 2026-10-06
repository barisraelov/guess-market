package guessmarket.engine.exception;

/**
 * Raised when a registration is attempted with a blank name.
 */
public class EmptyUserNameException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public EmptyUserNameException() {
        super("A user name is required after trimming leading and trailing blanks.");
    }
}
