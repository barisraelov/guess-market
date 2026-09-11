package guessmarket.engine.exception;

/**
 * Raised when the order book section of an event carries a value the system cannot work with.
 *
 * <p>The schema types both {@code initial} and {@code d} as a plain integer with no range
 * attached, so a negative number gets past schema validation untouched and has to be caught
 * here. Note what is deliberately <em>not</em> checked: an {@code initial} of zero is
 * explicitly allowed by the specification, and nothing anywhere requires {@code initial} to
 * divide evenly by {@code d}.</p>
 */
public class InvalidOrderBookDataException extends XmlContentException {

    private static final long serialVersionUID = 1L;

    public InvalidOrderBookDataException(String filePath, int eventId, String eventName, String reason) {
        super(filePath, "The file \"" + filePath + "\" cannot be used: event " + eventId + " (\"" + eventName
                + "\") cannot be loaded because " + reason + ".");
    }
}
