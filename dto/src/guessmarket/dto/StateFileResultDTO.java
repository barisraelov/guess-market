package guessmarket.dto;

import java.io.Serializable;

/**
 * Reports the outcome of saving or loading a system state file (bonus feature).
 */
public final class StateFileResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String fullFilePath;
    private final int eventsInState;

    public StateFileResultDTO(String fullFilePath, int eventsInState) {
        this.fullFilePath = fullFilePath;
        this.eventsInState = eventsInState;
    }

    /** The path actually used, including the extension the engine appended. */
    public String getFullFilePath() {
        return fullFilePath;
    }

    public int getEventsInState() {
        return eventsInState;
    }
}
