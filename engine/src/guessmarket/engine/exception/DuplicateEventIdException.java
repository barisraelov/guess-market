package guessmarket.engine.exception;

/**
 * Two events in the same file share an id, so events could not be told apart.
 */
public class DuplicateEventIdException extends XmlContentException {

    private static final long serialVersionUID = 1L;

    private final int duplicatedId;

    public DuplicateEventIdException(String filePath,
                                     int duplicatedId,
                                     String firstEventName,
                                     String secondEventName) {
        super(filePath, "Event id " + duplicatedId + " appears more than once: it is used both by \""
                + firstEventName + "\" and by \"" + secondEventName + "\". "
                + "Every event must have a unique id. Please give one of them a different id.");
        this.duplicatedId = duplicatedId;
    }

    public int getDuplicatedId() {
        return duplicatedId;
    }
}
