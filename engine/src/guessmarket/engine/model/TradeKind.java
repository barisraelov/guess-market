package guessmarket.engine.model;

import guessmarket.dto.TradeKindDTO;

/**
 * How a particular trade came about. The distinction matters because only some of these
 * move money into the event account, and only some of them set the "last traded price".
 */
public enum TradeKind {

    /** A purchase against the LMSR cost curve. The money goes to the event account. */
    LMSR_PURCHASE(TradeKindDTO.LMSR_PURCHASE),

    /**
     * The market maker's opening mint: he funds the event account and receives a matching
     * pair of shares for every base value he puts in. It has no counterparty and no
     * commission, and it does not establish a traded price.
     */
    INITIAL_MINT(TradeKindDTO.INITIAL_MINT),

    /** Existing shares changing hands between two users. The event account does not move. */
    RESALE(TradeKindDTO.RESALE),

    /**
     * Two buyers on opposite options funding a brand new pair between them. Their combined
     * payment goes to the event account, and both halves establish a traded price.
     */
    PEER_MINT(TradeKindDTO.PEER_MINT),

    /** The payout of a winning share when the event was decided. */
    SETTLEMENT(TradeKindDTO.SETTLEMENT);

    private final TradeKindDTO dto;

    TradeKind(TradeKindDTO dto) {
        this.dto = dto;
    }

    public TradeKindDTO toDTO() {
        return dto;
    }

    /** Whether a trade of this kind updates the option's last traded price. */
    public boolean setsLastTradedPrice() {
        return this == RESALE || this == PEER_MINT;
    }
}
