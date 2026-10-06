package guessmarket.dto;

import java.io.Serializable;

/**
 * The outcome of a market maker opening an event.
 */
public final class OpenResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int eventId;
    private String eventName;
    private long fundedCents;
    private long pairsMinted;
    private long remainderCents;
    private EventDetailsDTO eventAfterOpen;
    private UserSummaryDTO marketMakerAfterOpen;

    public OpenResultDTO() {
    }

    public OpenResultDTO(int eventId,
                         String eventName,
                         long fundedCents,
                         long pairsMinted,
                         long remainderCents,
                         EventDetailsDTO eventAfterOpen,
                         UserSummaryDTO marketMakerAfterOpen) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.fundedCents = fundedCents;
        this.pairsMinted = pairsMinted;
        this.remainderCents = remainderCents;
        this.eventAfterOpen = eventAfterOpen;
        this.marketMakerAfterOpen = marketMakerAfterOpen;
    }

    public int getEventId() {
        return eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public long getFundedCents() {
        return fundedCents;
    }

    public long getPairsMinted() {
        return pairsMinted;
    }

    public long getRemainderCents() {
        return remainderCents;
    }

    public EventDetailsDTO getEventAfterOpen() {
        return eventAfterOpen;
    }

    public UserSummaryDTO getMarketMakerAfterOpen() {
        return marketMakerAfterOpen;
    }
}
