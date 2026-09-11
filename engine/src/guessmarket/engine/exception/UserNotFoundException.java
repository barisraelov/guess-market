package guessmarket.engine.exception;

/**
 * Raised when a command names a user the system has never heard of.
 */
public class UserNotFoundException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    private final String requestedName;

    public UserNotFoundException(String requestedName) {
        super("There is no user called \"" + requestedName + "\" in the system.");
        this.requestedName = requestedName;
    }

    public String getRequestedName() {
        return requestedName;
    }
}
