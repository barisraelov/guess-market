package guessmarket.engine.model;

/**
 * What one holder of the winning option received when the event was decided.
 */
public class SettlementLine {

    private final String userName;
    private final long winningShares;
    private final long grossCents;
    private final long commissionCents;
    private final long netCents;

    public SettlementLine(String userName, long winningShares, long grossCents, long commissionCents, long netCents) {
        this.userName = userName;
        this.winningShares = winningShares;
        this.grossCents = grossCents;
        this.commissionCents = commissionCents;
        this.netCents = netCents;
    }

    public String getUserName() {
        return userName;
    }

    public long getWinningShares() {
        return winningShares;
    }

    /** The base value times the number of winning shares, before commission. */
    public long getGrossCents() {
        return grossCents;
    }

    /** Deducted from the payout and paid to the market maker, on an on-close event. */
    public long getCommissionCents() {
        return commissionCents;
    }

    public long getNetCents() {
        return netCents;
    }
}
