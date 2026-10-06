package guessmarket.dto;

import java.io.Serializable;
import java.util.List;

/**
 * A read-only snapshot of the full trading state of an event.
 */
public final class EventDetailsDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private EventSummaryDTO summary;
    private List<OptionStateDTO> optionStates;
    private long accountBalanceCents;
    private long totalCommissionCollectedCents;
    private List<TradeDTO> tradeHistoryLatestFirst;
    private List<OrderBookDTO> orderBooks;
    private List<ParticipantDTO> participants;
    private String winningOptionName;
    private long liquidityParameter;
    private long baseValueCents;
    private long openingInvestmentCents;
    private boolean mintingAllowed;
    private long marketMakerNetResultCents;

    public EventDetailsDTO() {
    }

    public EventDetailsDTO(EventSummaryDTO summary,
                           List<OptionStateDTO> optionStates,
                           long accountBalanceCents,
                           long totalCommissionCollectedCents,
                           List<TradeDTO> tradeHistoryLatestFirst,
                           List<OrderBookDTO> orderBooks,
                           List<ParticipantDTO> participants,
                           String winningOptionName,
                           long liquidityParameter,
                           long baseValueCents,
                           long openingInvestmentCents,
                           boolean mintingAllowed,
                           long marketMakerNetResultCents) {
        this.summary = summary;
        this.optionStates = DtoLists.copy(optionStates);
        this.accountBalanceCents = accountBalanceCents;
        this.totalCommissionCollectedCents = totalCommissionCollectedCents;
        this.tradeHistoryLatestFirst = DtoLists.copy(tradeHistoryLatestFirst);
        this.orderBooks = DtoLists.copy(orderBooks);
        this.participants = DtoLists.copy(participants);
        this.winningOptionName = winningOptionName;
        this.liquidityParameter = liquidityParameter;
        this.baseValueCents = baseValueCents;
        this.openingInvestmentCents = openingInvestmentCents;
        this.mintingAllowed = mintingAllowed;
        this.marketMakerNetResultCents = marketMakerNetResultCents;
    }

    public EventSummaryDTO getSummary() {
        return summary;
    }

    public List<OptionStateDTO> getOptionStates() {
        return DtoLists.view(optionStates);
    }

    public long getAccountBalanceCents() {
        return accountBalanceCents;
    }

    /** Compatibility with the first exercise's screens, which displayed money as a decimal. */
    public double getAccountBalance() {
        return accountBalanceCents / 100.0;
    }

    public long getTotalCommissionCollectedCents() {
        return totalCommissionCollectedCents;
    }

    public double getTotalCommissionCollected() {
        return totalCommissionCollectedCents / 100.0;
    }

    public List<TradeDTO> getTradeHistoryLatestFirst() {
        return DtoLists.view(tradeHistoryLatestFirst);
    }

    public List<OrderBookDTO> getOrderBooks() {
        return DtoLists.view(orderBooks);
    }

    public List<ParticipantDTO> getParticipants() {
        return DtoLists.view(participants);
    }

    public String getWinningOptionName() {
        return winningOptionName;
    }

    /** LMSR liquidity {@code b}, or zero for an order book event. */
    public long getLiquidityParameter() {
        return liquidityParameter;
    }

    /** Order-book base value in cents, or 100 cents for an LMSR event. */
    public long getBaseValueCents() {
        return baseValueCents;
    }

    public long getOpeningInvestmentCents() {
        return openingInvestmentCents;
    }

    public boolean isMintingAllowed() {
        return mintingAllowed;
    }

    public boolean isClosed() {
        return summary != null && summary.getStatus() == EventStatusDTO.CLOSED;
    }

    /**
     * The market maker's realised cash result on this event, in cents: everything taken
     * out of the event less everything put into it.
     */
    public long getMarketMakerNetResultCents() {
        return marketMakerNetResultCents;
    }

    public double getMarketMakerNetResult() {
        return marketMakerNetResultCents / 100.0;
    }
}
