package guessmarket.dto;

import java.io.Serializable;

/**
 * One movement through a user's cash account.
 */
public final class AccountEntryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int sequenceNumber;
    private String reason;
    private long deltaCents;
    private long balanceAfterCents;

    public AccountEntryDTO() {
    }

    public AccountEntryDTO(int sequenceNumber, String reason, long deltaCents, long balanceAfterCents) {
        this.sequenceNumber = sequenceNumber;
        this.reason = reason;
        this.deltaCents = deltaCents;
        this.balanceAfterCents = balanceAfterCents;
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public String getReason() {
        return reason;
    }

    public long getDeltaCents() {
        return deltaCents;
    }

    public long getBalanceAfterCents() {
        return balanceAfterCents;
    }
}
