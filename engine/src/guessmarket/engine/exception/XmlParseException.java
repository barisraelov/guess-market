package guessmarket.engine.exception;

/**
 * The file exists and has the right extension, but it could not be turned into the
 * expected object model - it is malformed, or it does not follow the Guess Market schema.
 */
public class XmlParseException extends FileLoadException {

    private static final long serialVersionUID = 1L;

    public XmlParseException(String filePath, String reason, Throwable cause) {
        super(filePath, "The file \"" + filePath + "\" could not be read as a Guess Market XML file: "
                + reason + ". Please make sure the file follows the exercise schema "
                + "(a Guess-Market root element containing GM-events).", cause);
    }
}
