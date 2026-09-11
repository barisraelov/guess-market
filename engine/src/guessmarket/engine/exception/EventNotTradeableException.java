package guessmarket.engine.exception;

import guessmarket.engine.model.EventStatus;

/**
 * Raised when a trade is attempted on an event that is not open for trading, either because
 * its market maker has not started it yet or because it has already been decided.
 */
public class EventNotTradeableException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    private final EventStatus status;

    public EventNotTradeableException(int eventId, String eventName, EventStatus status) {
        super("Event " + eventId + " (\"" + eventName + "\") is not open for trading: " + describe(status) + ".");
        this.status = status;
    }

    public EventStatus getStatus() {
        return status;
    }

    private static String describe(EventStatus status) {
        switch (status) {
            case NOT_STARTED:
                return "its market maker has not started it yet";
            case CLOSED:
                return "it has already been decided and closed";
            default:
                return "it is in state " + status;
        }
    }
}
