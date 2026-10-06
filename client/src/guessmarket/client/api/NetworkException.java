package guessmarket.client.api;

/**
 * The request could not be completed because the Guess Market server is unreachable,
 * or because this client could not run the request locally (the executor is full or
 * closed). The message is safe to show to a user and is not an HTTP error from the server.
 */
public final class NetworkException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NetworkException(String message) {
        super(message);
    }

    public NetworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
