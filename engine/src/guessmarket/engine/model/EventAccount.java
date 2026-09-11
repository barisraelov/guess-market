package guessmarket.engine.model;

import guessmarket.engine.money.Cents;

import java.io.Serial;
import java.io.Serializable;

/**
 * The money held by a single event - its "contract" account - in whole cents.
 *
 * <p>What flows in: the market maker's opening funding, LMSR purchase payments, and the
 * combined payment of two users who mint a new pair of shares between them. What does not
 * flow in: commission, which now goes straight to the market maker's own account, and the
 * proceeds of a resale, which go to the seller.</p>
 *
 * <p>What flows out: the payout to the holders of the winning option, and finally whatever
 * is left over, which returns to the market maker. The account therefore always ends at
 * exactly zero, and that is checked as an invariant.</p>
 */
public class EventAccount implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private long balanceCents;
    private long fundedByMarketMakerCents;
    private long commissionCollectedCents;

    public long getBalanceCents() {
        return balanceCents;
    }

    /** Everything the market maker has put into this event in order to run it. */
    public long getFundedByMarketMakerCents() {
        return fundedByMarketMakerCents;
    }

    /**
     * Total commission this event has actually generated so far.
     *
     * <p>The money itself sits in the market maker's account rather than here; this is the
     * running total the event screen has to display.</p>
     */
    public long getCommissionCollectedCents() {
        return commissionCollectedCents;
    }

    void fund(long amountCents) {
        balanceCents = Cents.plus(balanceCents, amountCents);
        fundedByMarketMakerCents = Cents.plus(fundedByMarketMakerCents, amountCents);
    }

    void deposit(long amountCents) {
        balanceCents = Cents.plus(balanceCents, amountCents);
    }

    void withdraw(long amountCents) {
        balanceCents = Cents.minus(balanceCents, amountCents);
    }

    void noteCommission(long amountCents) {
        commissionCollectedCents = Cents.plus(commissionCollectedCents, amountCents);
    }
}
