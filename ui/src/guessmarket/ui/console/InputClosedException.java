package guessmarket.ui.console;

/**
 * Raised when standard input runs dry before the user chose to exit, which happens when
 * the application is driven by a script or a redirected file rather than by a person.
 * It unwinds to the main loop, which then shuts down in an orderly way.
 */
public class InputClosedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InputClosedException() {
        super("Input stream closed");
    }
}
