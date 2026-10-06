package guessmarket.dto;

import java.io.Serializable;

/**
 * JSON body for an LMSR purchase. The event id travels in the URL.
 */
public final class LmsrBuyRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private int optionNumber;
    private long quantity;

    public LmsrBuyRequest() {
    }

    public LmsrBuyRequest(int optionNumber, long quantity) {
        this.optionNumber = optionNumber;
        this.quantity = quantity;
    }

    public int getOptionNumber() {
        return optionNumber;
    }

    public void setOptionNumber(int optionNumber) {
        this.optionNumber = optionNumber;
    }

    public long getQuantity() {
        return quantity;
    }

    public void setQuantity(long quantity) {
        this.quantity = quantity;
    }
}
