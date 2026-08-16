package guessmarket.dto;

import java.io.Serializable;

/**
 * The outcome of closing an event: the settlement breakdown, plus the final state of the
 * event so the caller can present the summary immediately.
 */
public final class CloseResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String winningOptionName;
    private final long winningShares;
    private final double grossPayout;
    private final double closingCommission;
    private final double netPaidToWinners;
    private final EventDetailsDTO eventAfterClose;

    public CloseResultDTO(String winningOptionName,
                          long winningShares,
                          double grossPayout,
                          double closingCommission,
                          double netPaidToWinners,
                          EventDetailsDTO eventAfterClose) {
        this.winningOptionName = winningOptionName;
        this.winningShares = winningShares;
        this.grossPayout = grossPayout;
        this.closingCommission = closingCommission;
        this.netPaidToWinners = netPaidToWinners;
        this.eventAfterClose = eventAfterClose;
    }

    public String getWinningOptionName() {
        return winningOptionName;
    }

    public long getWinningShares() {
        return winningShares;
    }

    /** The full payout the winning shares are worth, before the closing commission. */
    public double getGrossPayout() {
        return grossPayout;
    }

    public double getClosingCommission() {
        return closingCommission;
    }

    public double getNetPaidToWinners() {
        return netPaidToWinners;
    }

    public EventDetailsDTO getEventAfterClose() {
        return eventAfterClose;
    }
}
