package guessmarket.dto;

/**
 * Which of the two trading mechanisms an event runs on.
 */
public enum EventKindDTO {

    LMSR("LMSR"),
    ORDER_BOOK("Order Book");

    private final String displayName;

    EventKindDTO(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
