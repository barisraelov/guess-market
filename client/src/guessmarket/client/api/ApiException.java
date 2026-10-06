package guessmarket.client.api;

/**
 * An HTTP API failure with an English message taken from {@code ErrorResponse}.
 */
public final class ApiException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int status;

    public ApiException(int status, String message) {
        super(message == null || message.isBlank() ? "The server returned an error." : message);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
