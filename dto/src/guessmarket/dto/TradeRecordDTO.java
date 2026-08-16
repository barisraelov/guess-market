package guessmarket.dto;

import java.io.Serializable;

/**
 * A read-only snapshot of a single trade that took place in an event.
 */
public final class TradeRecordDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int sequenceNumber;
    private final String optionName;
    private final long quantity;
    private final double sharesCost;
    private final double commissionPaid;

    public TradeRecordDTO(int sequenceNumber,
                          String optionName,
                          long quantity,
                          double sharesCost,
                          double commissionPaid) {
        this.sequenceNumber = sequenceNumber;
        this.optionName = optionName;
        this.quantity = quantity;
        this.sharesCost = sharesCost;
        this.commissionPaid = commissionPaid;
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public String getOptionName() {
        return optionName;
    }

    public long getQuantity() {
        return quantity;
    }

    /** The price paid for the shares themselves, excluding commission. */
    public double getSharesCost() {
        return sharesCost;
    }

    public double getCommissionPaid() {
        return commissionPaid;
    }

    public double getTotalPaid() {
        return sharesCost + commissionPaid;
    }
}
