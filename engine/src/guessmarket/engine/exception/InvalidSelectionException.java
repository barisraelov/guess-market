package guessmarket.engine.exception;

/**
 * A 1-based selection number sent by the caller falls outside the list it refers to.
 * The engine never trusts the UI to have range-checked the user's choice.
 */
public class InvalidSelectionException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public InvalidSelectionException(String whatWasSelected, int selection, int optionCount) {
        super("\"" + selection + "\" is not a valid " + whatWasSelected + " selection. "
                + "Please choose a number between 1 and " + optionCount + ".");
    }
}
