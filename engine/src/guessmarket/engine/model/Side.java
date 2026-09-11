package guessmarket.engine.model;

import guessmarket.dto.SideDTO;
import guessmarket.engine.exception.InvalidSideException;

/**
 * Which way round an order faces.
 */
public enum Side {

    BUY(SideDTO.BUY),
    SELL(SideDTO.SELL);

    private final SideDTO dto;

    Side(SideDTO dto) {
        this.dto = dto;
    }

    public SideDTO toDTO() {
        return dto;
    }

    public static Side fromDto(SideDTO dto) {
        if (dto == null) {
            throw new InvalidSideException();
        }
        return dto == SideDTO.BUY ? BUY : SELL;
    }

    public Side opposite() {
        return this == BUY ? SELL : BUY;
    }
}
