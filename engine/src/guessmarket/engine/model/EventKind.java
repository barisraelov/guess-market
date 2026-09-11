package guessmarket.engine.model;

import guessmarket.dto.EventKindDTO;

/**
 * Which of the two trading mechanisms an event runs on.
 */
public enum EventKind {

    /** Hanson's scoring rule: the market itself is the counterparty and always quotes a price. */
    LMSR(EventKindDTO.LMSR),

    /** A central limit order book: users trade with each other, and new shares are minted in pairs. */
    ORDER_BOOK(EventKindDTO.ORDER_BOOK);

    private final EventKindDTO dto;

    EventKind(EventKindDTO dto) {
        this.dto = dto;
    }

    public EventKindDTO toDTO() {
        return dto;
    }
}
