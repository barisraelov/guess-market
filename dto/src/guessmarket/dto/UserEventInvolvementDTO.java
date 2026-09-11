package guessmarket.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One user's involvement in one event, as the user screen has to show it.
 */
public final class UserEventInvolvementDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int eventId;
    private final String eventName;
    private final EventKindDTO kind;
    private final EventStatusDTO status;
    private final boolean marketMaker;
    private final List<HoldingDTO> holdings;
    private final long totalCommissionPaidCents;
    private final long netCashFlowCents;
    private final List<TradeDTO> tradesLatestFirst;
    private final String winningOptionName;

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
        this.holdings = Collections.unmodifiableList(new ArrayList<>(holdings));
        this.totalCommissionPaidCents = totalCommissionPaidCents;
        this.netCashFlowCents = netCashFlowCents;
        this.tradesLatestFirst = Collections.unmodifiableList(new ArrayList<>(tradesLatestFirst));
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
        return holdings;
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
        return tradesLatestFirst;
    }

    public String getWinningOptionName() {
        return winningOptionName;
    }
}
