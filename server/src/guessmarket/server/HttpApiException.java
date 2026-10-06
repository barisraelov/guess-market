package guessmarket.server;

/**
 * An HTTP-facing failure with an English message safe to send to the client.
 */
public final class HttpApiException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int status;

    public HttpApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int status() {
        return status;
    }

    public static HttpApiException badRequest(String message) {
        return new HttpApiException(400, message);
    }

    public static HttpApiException unauthorized() {
        return new HttpApiException(401, "Not signed in.");
    }

    public static HttpApiException nameTaken(String displayName) {
        return new HttpApiException(409, "The name \"" + displayName + "\" is already signed in.");
    }

    public static HttpApiException alreadySignedIn(String displayName) {
        return new HttpApiException(409, "This session is already signed in as \"" + displayName + "\".");
    }

    public static HttpApiException conflict(String message) {
        return new HttpApiException(409, message);
    }

    public static HttpApiException payloadTooLarge() {
        return new HttpApiException(413, "The uploaded file exceeds the 5MB limit.");
    }

    public static HttpApiException jsonTooLarge() {
        return new HttpApiException(413, "The JSON request body exceeds the 64 KiB limit.");
    }
}
