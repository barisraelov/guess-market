package guessmarket.engine.exception;

/**
 * Raised when a user claims to be the market maker of an event that the file never defines.
 *
 * <p>This is the fault deliberately planted in the supplied {@code error-3.xml}.</p>
 */
public class MarketMakerReferenceException extends XmlContentException {

    private static final long serialVersionUID = 1L;

    private final int eventId;

    public MarketMakerReferenceException(String filePath, String userName, int eventId) {
        super(filePath, "The file \"" + filePath + "\" cannot be used: the user \"" + userName
                + "\" is listed as the market maker of event " + eventId + ", but no such event is defined.");
        this.eventId = eventId;
    }

    public int getEventId() {
        return eventId;
    }
}
