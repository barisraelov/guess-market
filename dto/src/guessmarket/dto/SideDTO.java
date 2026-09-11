package guessmarket.dto;

/**
 * Which way round an order faces.
 */
public enum SideDTO {

    BUY("Buy"),
    SELL("Sell");

    private final String displayName;

    SideDTO(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
