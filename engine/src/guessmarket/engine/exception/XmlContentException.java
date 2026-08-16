package guessmarket.engine.exception;

/**
 * Base type for content problems: the file parsed correctly but the data inside it does
 * not make sense for the application.
 */
public class XmlContentException extends FileLoadException {

    private static final long serialVersionUID = 1L;

    public XmlContentException(String filePath, String message) {
        super(filePath, message);
    }
}
