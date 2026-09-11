package guessmarket.engine.model;

import java.io.Serializable;

/**
 * One line in a user's account statement: what happened, what it was worth, and what the
 * balance stood at afterwards.
 *
 * <p>Kept for every movement of money, including the ones caused by somebody else's trade
 * such as a commission arriving in the market maker's account.</p>
 */
public class AccountEntry implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int sequenceNumber;
    private final String reason;
    private final long amountCents;
    private final long balanceAfterCents;

    public AccountEntry(int sequenceNumber, String reason, long amountCents, long balanceAfterCents) {
        this.sequenceNumber = sequenceNumber;
        this.reason = reason;
        this.amountCents = amountCents;
        this.balanceAfterCents = balanceAfterCents;
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public String getReason() {
        return reason;
    }

    /** Positive when money came in, negative when it went out. */
    public long getAmountCents() {
        return amountCents;
    }

    public long getBalanceAfterCents() {
        return balanceAfterCents;
    }
}
