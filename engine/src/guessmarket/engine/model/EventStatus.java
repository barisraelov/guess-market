package guessmarket.engine.model;

import guessmarket.dto.EventStatusDTO;

/**
 * Where an event stands in its lifecycle.
 *
 * <p>Every event is loaded from the file as {@link #NOT_STARTED}. Its market maker turns it
 * on, trading happens, and the same market maker decides it. The path runs one way only: a
 * closed event can never be reopened.</p>
 */
public enum EventStatus {

    /** Loaded but not yet opened by its market maker. No trading is possible. */
    NOT_STARTED(EventStatusDTO.NOT_STARTED),

    /** Open for trading. */
    ACTIVE(EventStatusDTO.ACTIVE),

    /** Decided and settled. Nothing further can happen to it. */
    CLOSED(EventStatusDTO.CLOSED);

    private final EventStatusDTO dto;

    EventStatus(EventStatusDTO dto) {
        this.dto = dto;
    }

    public EventStatusDTO toDTO() {
        return dto;
    }
}
