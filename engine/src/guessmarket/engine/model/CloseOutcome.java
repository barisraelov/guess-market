package guessmarket.engine.model;

import java.io.Serializable;

/**
 * How an event settled: what the winning shares were worth, what the closing commission
 * took, and what the holders actually received.
 */
public class CloseOutcome implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String winningOptionName;
    private final long winningShares;
    private final double grossPayout;
    private final double closingCommission;

    CloseOutcome(String winningOptionName,
                 long winningShares,
                 double grossPayout,
                 double closingCommission) {
        this.winningOptionName = winningOptionName;
        this.winningShares = winningShares;
        this.grossPayout = grossPayout;
        this.closingCommission = closingCommission;
    }

    public String getWinningOptionName() {
        return winningOptionName;
    }

    public long getWinningShares() {
        return winningShares;
    }

    public double getGrossPayout() {
        return grossPayout;
    }

    public double getClosingCommission() {
        return closingCommission;
    }

    public double getNetPaidToWinners() {
        return grossPayout - closingCommission;
    }
}
