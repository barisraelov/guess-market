package guessmarket.engine.exception;

/**
 * Two events share the same name after trim and case-folding, either inside the file
 * or against an event that is already in the system.
 */
public class DuplicateEventNameException extends EventImportException {

    private static final long serialVersionUID = 1L;

    public DuplicateEventNameException(String firstName, String secondName) {
        super("Event name \"" + secondName + "\" duplicates \"" + firstName
                + "\" after trimming blanks and ignoring case.");
    }
}
