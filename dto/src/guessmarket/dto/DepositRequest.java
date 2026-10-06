package guessmarket.dto;

import java.io.Serializable;

/**
 * JSON body for {@code POST /me/deposit}. Amount is in cents after the client conversion.
 */
public final class DepositRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private long amountCents;

    public DepositRequest() {
    }

    public DepositRequest(long amountCents) {
        this.amountCents = amountCents;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public void setAmountCents(long amountCents) {
        this.amountCents = amountCents;
    }
}
