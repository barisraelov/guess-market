package guessmarket.dto;

/**
 * The lifecycle status of an event, as exposed to consumers of the engine.
 */
public enum EventStatusDTO {

    NOT_STARTED("Not started"),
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
