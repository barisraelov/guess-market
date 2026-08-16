package guessmarket.engine.exception;

/**
 * Base type for every failure that can occur while taking in a system details file.
 * Carries the offending path so the caller can echo it back to the user.
 */
public class FileLoadException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    private final String filePath;

    public FileLoadException(String filePath, String message) {
        super(message);
        this.filePath = filePath;
    }

    public FileLoadException(String filePath, String message, Throwable cause) {
        super(message, cause);
        this.filePath = filePath;
    }

    public String getFilePath() {
        return filePath;
    }
}
