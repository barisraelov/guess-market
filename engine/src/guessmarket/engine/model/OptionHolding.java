package guessmarket.engine.model;

import guessmarket.engine.money.Cents;

import java.io.Serial;
import java.io.Serializable;

/**
 * What one user holds in one option of one event, and what it cost him.
 *
 * <p>The paid and commission totals are cumulative over this option: purchases, and the
 * on-close commission charged against a winning holding at settlement. That is what the
 * user screen has to show alongside the quantity.</p>
 */
public class OptionHolding implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private long shares;
    private long sharesAtSettlement;
    private long totalPaidCents;
    private long totalCommissionCents;

    public long getShares() {
        return shares;
    }

    /**
     * How many shares the user was holding at the moment the event was decided.
     *
     * <p>Settlement redeems the winning shares and voids the losing ones, so {@link #getShares()}
     * legitimately drops to zero. This keeps the figure the closed-event screens need to
     * show, without pretending the shares still exist.</p>
     */
    public long getSharesAtSettlement() {
        return sharesAtSettlement;
    }

    public long getTotalPaidCents() {
        return totalPaidCents;
    }

    public long getTotalCommissionCents() {
        return totalCommissionCents;
    }

    void addBought(long quantity, long paidCents, long commissionCents) {
        shares = Cents.plus(shares, quantity);
        totalPaidCents = Cents.plus(totalPaidCents, paidCents);
        totalCommissionCents = Cents.plus(totalCommissionCents, commissionCents);
    }

    void addCommission(long commissionCents) {
        totalCommissionCents = Cents.plus(totalCommissionCents, commissionCents);
    }

    void removeSold(long quantity) {
        shares = Cents.minus(shares, quantity);
    }

    /** Redeems the holding at settlement, remembering what it was. */
    void settle() {
        sharesAtSettlement = shares;
        shares = 0L;
    }
}
