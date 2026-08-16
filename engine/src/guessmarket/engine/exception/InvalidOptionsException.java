package guessmarket.engine.exception;

/**
 * An event does not offer exactly two distinct, named outcomes.
 */
public class InvalidOptionsException extends XmlContentException {

    private static final long serialVersionUID = 1L;

    public InvalidOptionsException(String filePath, int eventId, String eventName, String reason) {
        super(filePath, "The options of event " + eventId + " (\"" + eventName + "\") are invalid: "
                + reason + ". Every event must offer exactly two different, non-empty options.");
    }
}
