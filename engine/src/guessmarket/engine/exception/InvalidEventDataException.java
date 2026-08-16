package guessmarket.engine.exception;

/**
 * An event carries a value that the application cannot work with: a missing name or
 * description, a non-positive liquidity parameter, an unknown commission type, and so on.
 */
public class InvalidEventDataException extends XmlContentException {

    private static final long serialVersionUID = 1L;

    public InvalidEventDataException(String filePath, int eventId, String eventName, String reason) {
        super(filePath, "Event " + eventId + " (\"" + eventName + "\") contains invalid data: " + reason + ".");
    }

    public InvalidEventDataException(String filePath, String reason) {
        super(filePath, "The file contains invalid data: " + reason + ".");
    }
}
