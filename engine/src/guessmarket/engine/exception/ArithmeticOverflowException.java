package guessmarket.engine.exception;

/**
 * A money, commission or quantity calculation cannot be represented in a 64-bit integer.
 */
public class ArithmeticOverflowException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public ArithmeticOverflowException(String message) {
        super(message);
    }

    public ArithmeticOverflowException(String message, Throwable cause) {
        super(message, cause);
    }
}
