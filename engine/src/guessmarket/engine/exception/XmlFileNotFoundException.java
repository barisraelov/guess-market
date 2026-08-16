package guessmarket.engine.exception;

/**
 * The given path does not point at a readable file.
 */
public class XmlFileNotFoundException extends FileLoadException {

    private static final long serialVersionUID = 1L;

    public XmlFileNotFoundException(String filePath, String reason) {
        super(filePath, "No file could be read from the path \"" + filePath + "\": " + reason
                + ". Please supply the full path to an existing .xml file.");
    }
}
