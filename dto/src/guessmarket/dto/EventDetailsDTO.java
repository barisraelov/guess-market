package guessmarket.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A read-only snapshot of the full trading state of an event: this is the payload behind
 * command 3, and it is also echoed after a purchase (command 4) and after a close (command 5).
 */
public final class EventDetailsDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final EventSummaryDTO summary;
    private final List<OptionStateDTO> optionStates;
    private final double accountBalance;
    private final double totalCommissionCollected;
    private final List<TradeRecordDTO> tradeHistoryLatestFirst;
    private final String winningOptionName;
    private final double marketMakerNetResult;

    public EventDetailsDTO(EventSummaryDTO summary,
                           List<OptionStateDTO> optionStates,
                           double accountBalance,
                           double totalCommissionCollected,
                           List<TradeRecordDTO> tradeHistoryLatestFirst,
                           String winningOptionName,
                           double marketMakerNetResult) {
        this.summary = summary;
        this.optionStates = Collections.unmodifiableList(new ArrayList<>(optionStates));
        this.accountBalance = accountBalance;
        this.totalCommissionCollected = totalCommissionCollected;
        this.tradeHistoryLatestFirst =
                Collections.unmodifiableList(new ArrayList<>(tradeHistoryLatestFirst));
        this.winningOptionName = winningOptionName;
        this.marketMakerNetResult = marketMakerNetResult;
    }

    public EventSummaryDTO getSummary() {
        return summary;
    }

    public List<OptionStateDTO> getOptionStates() {
        return optionStates;
    }

    /** The money currently held by the event (contract) account. */
    public double getAccountBalance() {
        return accountBalance;
    }

    public double getTotalCommissionCollected() {
        return totalCommissionCollected;
    }

    public List<TradeRecordDTO> getTradeHistoryLatestFirst() {
        return tradeHistoryLatestFirst;
    }

    /** The winning option name, or {@code null} while the event is still active. */
    public String getWinningOptionName() {
        return winningOptionName;
    }

    /**
     * What running this event ended up costing (negative) or earning (positive) the market
     * maker, relative to the subsidy it originally injected.
     */
    public double getMarketMakerNetResult() {
        return marketMakerNetResult;
    }

    public boolean isClosed() {
        return summary.getStatus() == EventStatusDTO.CLOSED;
    }
}
