package guessmarket.engine.exception;

/**
 * Raised when a user in the file is described in a way the system cannot work with, such as
 * an empty name or an opening balance that is not a positive amount.
 */
public class InvalidUserDataException extends XmlContentException {

    private static final long serialVersionUID = 1L;

    public InvalidUserDataException(String filePath, String userName, String reason) {
        super(filePath, "The file \"" + filePath + "\" cannot be used: the user \"" + userName
                + "\" cannot be loaded because " + reason + ".");
    }
}
