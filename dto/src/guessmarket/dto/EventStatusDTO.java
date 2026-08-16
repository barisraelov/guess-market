package guessmarket.dto;

/**
 * The lifecycle status of an event, as exposed to consumers of the engine.
 */
public enum EventStatusDTO {

    ACTIVE("Active"),
    CLOSED("Closed");

    private final String displayName;

    EventStatusDTO(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
