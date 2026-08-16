package guessmarket.engine.model;

import guessmarket.dto.EventStatusDTO;

/**
 * Where an event stands in its lifecycle. Every event starts active and can be decided
 * exactly once.
 */
public enum EventStatus {

    ACTIVE(EventStatusDTO.ACTIVE),
    CLOSED(EventStatusDTO.CLOSED);

    private final EventStatusDTO dto;

    EventStatus(EventStatusDTO dto) {
        this.dto = dto;
    }

    public EventStatusDTO toDTO() {
        return dto;
    }
}
