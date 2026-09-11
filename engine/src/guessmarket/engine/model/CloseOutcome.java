package guessmarket.engine.model;

import java.util.Collections;
import java.util.List;

/**
 * What happened when an event was decided and settled.
 */
public class CloseOutcome {

    private final int eventId;
    private final String eventName;
    private final String winningOptionName;
    private final long totalWinningShares;
    private final long grossPayoutCents;
    private final long commissionToMarketMakerCents;
    private final long leftoverReturnedToMarketMakerCents;
    private final int cancelledOrderCount;
    private final List<SettlementLine> settlementLines;

    public CloseOutcome(int eventId,
                        String eventName,
                        String winningOptionName,
                        long totalWinningShares,
                        long grossPayoutCents,
                        long commissionToMarketMakerCents,
                        long leftoverReturnedToMarketMakerCents,
                        int cancelledOrderCount,
                        List<SettlementLine> settlementLines) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.winningOptionName = winningOptionName;
        this.totalWinningShares = totalWinningShares;
        this.grossPayoutCents = grossPayoutCents;
        this.commissionToMarketMakerCents = commissionToMarketMakerCents;
        this.leftoverReturnedToMarketMakerCents = leftoverReturnedToMarketMakerCents;
        this.cancelledOrderCount = cancelledOrderCount;
        this.settlementLines = settlementLines;
    }

    public int getEventId() {
        return eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public String getWinningOptionName() {
        return winningOptionName;
    }

    public long getTotalWinningShares() {
        return totalWinningShares;
    }

    public long getGrossPayoutCents() {
        return grossPayoutCents;
    }

    public long getCommissionToMarketMakerCents() {
        return commissionToMarketMakerCents;
    }

    /**
     * Whatever was still in the event account once the winners had been paid, handed back to
     * the market maker so the account ends at zero.
     */
    public long getLeftoverReturnedToMarketMakerCents() {
        return leftoverReturnedToMarketMakerCents;
    }

    /** Resting orders torn up because the event is over. */
    public int getCancelledOrderCount() {
        return cancelledOrderCount;
    }

    public List<SettlementLine> getSettlementLines() {
        return Collections.unmodifiableList(settlementLines);
    }
}
