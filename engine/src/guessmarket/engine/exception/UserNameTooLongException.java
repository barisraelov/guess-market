package guessmarket.engine.exception;

import guessmarket.dto.UserNameLimits;

/**
 * Raised when a registration name exceeds the Unicode code-point limit after stripping.
 */
public class UserNameTooLongException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public UserNameTooLongException() {
        super(UserNameLimits.TOO_LONG);
    }
}
