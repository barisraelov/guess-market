package guessmarket.dto;

import java.io.Serializable;

/**
 * The outcome of closing an event: the settlement breakdown, plus the final state.
 */
public final class CloseResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String winningOptionName;
    private final long winningShares;
    private final long grossPayoutCents;
    private final long closingCommissionCents;
    private final long leftoverReturnedCents;
    private final int cancelledOrderCount;
    private final EventDetailsDTO eventAfterClose;

    public CloseResultDTO(String winningOptionName,
                          long winningShares,
                          long grossPayoutCents,
                          long closingCommissionCents,
                          long leftoverReturnedCents,
                          int cancelledOrderCount,
                          EventDetailsDTO eventAfterClose) {
        this.winningOptionName = winningOptionName;
        this.winningShares = winningShares;
        this.grossPayoutCents = grossPayoutCents;
        this.closingCommissionCents = closingCommissionCents;
        this.leftoverReturnedCents = leftoverReturnedCents;
        this.cancelledOrderCount = cancelledOrderCount;
        this.eventAfterClose = eventAfterClose;
    }

    public String getWinningOptionName() {
        return winningOptionName;
    }

    public long getWinningShares() {
        return winningShares;
    }

    public long getGrossPayoutCents() {
        return grossPayoutCents;
    }

    public long getClosingCommissionCents() {
        return closingCommissionCents;
    }

    public long getLeftoverReturnedCents() {
        return leftoverReturnedCents;
    }

    public int getCancelledOrderCount() {
        return cancelledOrderCount;
    }

    public double getGrossPayout() {
        return grossPayoutCents / 100.0;
    }

    public double getClosingCommission() {
        return closingCommissionCents / 100.0;
    }

    public double getNetPaidToWinners() {
        return (grossPayoutCents - closingCommissionCents) / 100.0;
    }

    public EventDetailsDTO getEventAfterClose() {
        return eventAfterClose;
    }
}
