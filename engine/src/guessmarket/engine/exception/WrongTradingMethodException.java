package guessmarket.engine.exception;

import guessmarket.engine.model.EventKind;

/**
 * Raised when a command is aimed at the wrong kind of event: submitting a priced order to an
 * LMSR event, or buying at the market price on an order book event.
 */
public class WrongTradingMethodException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public WrongTradingMethodException(int eventId, String eventName, EventKind actual, String attemptedAction) {
        super("Event " + eventId + " (\"" + eventName + "\") is a " + describe(actual)
                + " event, so " + attemptedAction + " does not apply to it.");
    }

    private static String describe(EventKind kind) {
        return kind == EventKind.LMSR ? "LMSR" : "order book";
    }
}
