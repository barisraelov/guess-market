package guessmarket.engine.exception;

/**
 * An operation was requested that only makes sense once a valid file has been loaded.
 */
public class NoFileLoadedException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public NoFileLoadedException() {
        super("No valid system details file is currently loaded, so there is nothing to work with. "
                + "Please use command 1 to load an XML file first.");
    }
}
