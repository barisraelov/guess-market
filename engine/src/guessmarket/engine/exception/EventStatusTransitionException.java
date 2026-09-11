package guessmarket.engine.exception;

import guessmarket.engine.model.EventStatus;

/**
 * Raised when an event is asked to move to a state it cannot reach from where it is: opening
 * one that is already running or already decided, or closing one that never started.
 *
 * <p>A decided event in particular can never be reopened.</p>
 */
public class EventStatusTransitionException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public EventStatusTransitionException(int eventId, String eventName, EventStatus current, String attemptedAction) {
        super("Event " + eventId + " (\"" + eventName + "\") cannot be " + attemptedAction
                + " because it is currently " + describe(current) + ".");
    }

    private static String describe(EventStatus status) {
        switch (status) {
            case NOT_STARTED:
                return "not started";
            case ACTIVE:
                return "already active";
            case CLOSED:
                return "closed, and a closed event can never be reopened";
            default:
                return status.toString();
        }
    }
}
