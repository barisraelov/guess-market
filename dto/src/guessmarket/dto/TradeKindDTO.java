package guessmarket.dto;

/**
 * How a particular trade came about.
 */
public enum TradeKindDTO {

    LMSR_PURCHASE("LMSR purchase"),
    INITIAL_MINT("Initial mint"),
    RESALE("Resale"),
    PEER_MINT("Peer mint"),
    SETTLEMENT("Settlement");

    private final String displayName;

    TradeKindDTO(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
