package guessmarket.engine.model;

import java.io.Serializable;

/**
 * A single completed purchase, kept so the event can replay its own trading history.
 */
public class TradeRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int sequenceNumber;
    private final String optionName;
    private final long quantity;
    private final double sharesCost;
    private final double commissionPaid;

    public TradeRecord(int sequenceNumber,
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

    public double getSharesCost() {
        return sharesCost;
    }

    public double getCommissionPaid() {
        return commissionPaid;
    }
}
