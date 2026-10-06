package guessmarket.dto;

import java.io.Serializable;
import java.util.List;

/**
 * One user's involvement in one event, as the user screen has to show it.
 */
public final class UserEventInvolvementDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int eventId;
    private String eventName;
    private EventKindDTO kind;
    private EventStatusDTO status;
    private boolean marketMaker;
    private List<HoldingDTO> holdings;
    private long totalCommissionPaidCents;
    private long netCashFlowCents;
    private List<TradeDTO> tradesLatestFirst;
    private String winningOptionName;

    public UserEventInvolvementDTO() {
    }

    public UserEventInvolvementDTO(int eventId,
                                   String eventName,
                                   EventKindDTO kind,
                                   EventStatusDTO status,
                                   boolean marketMaker,
                                   List<HoldingDTO> holdings,
                                   long totalCommissionPaidCents,
                                   long netCashFlowCents,
                                   List<TradeDTO> tradesLatestFirst,
                                   String winningOptionName) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.kind = kind;
        this.status = status;
        this.marketMaker = marketMaker;
        this.holdings = DtoLists.copy(holdings);
        this.totalCommissionPaidCents = totalCommissionPaidCents;
        this.netCashFlowCents = netCashFlowCents;
        this.tradesLatestFirst = DtoLists.copy(tradesLatestFirst);
        this.winningOptionName = winningOptionName;
    }

    public int getEventId() {
        return eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public EventKindDTO getKind() {
        return kind;
    }

    public EventStatusDTO getStatus() {
        return status;
    }

    public boolean isMarketMaker() {
        return marketMaker;
    }

    public List<HoldingDTO> getHoldings() {
        return DtoLists.view(holdings);
    }

    public long getTotalCommissionPaidCents() {
        return totalCommissionPaidCents;
    }

    /**
     * Realised profit or loss on this event: cash taken out less cash put in.
     *
     * <p>Once the event is closed this is the final result, including settlement. While it
     * is still running, shares still held have not been redeemed yet.</p>
     */
    public long getNetCashFlowCents() {
        return netCashFlowCents;
    }

    public List<TradeDTO> getTradesLatestFirst() {
        return DtoLists.view(tradesLatestFirst);
    }

    public String getWinningOptionName() {
        return winningOptionName;
    }
}
