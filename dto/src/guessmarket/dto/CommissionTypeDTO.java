package guessmarket.dto;

/**
 * The commission collection method of an event, as exposed to consumers of the engine.
 */
public enum CommissionTypeDTO {

    ON_PURCHASE("on-purchase"),
    ON_CLOSE("on-close");

    private final String displayName;

    CommissionTypeDTO(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
