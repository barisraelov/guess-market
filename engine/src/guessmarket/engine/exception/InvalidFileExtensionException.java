package guessmarket.engine.exception;

/**
 * The given path does not end with the required {@code .xml} extension.
 */
public class InvalidFileExtensionException extends FileLoadException {

    private static final long serialVersionUID = 1L;

    public InvalidFileExtensionException(String filePath) {
        super(filePath, "The file \"" + filePath + "\" is not an XML file. "
                + "The system details file must end with the .xml extension.");
    }
}
