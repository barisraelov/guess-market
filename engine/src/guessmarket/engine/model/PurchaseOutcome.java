package guessmarket.engine.model;

import java.io.Serializable;

/**
 * What a purchase ended up costing, split into the shares themselves and the commission.
 */
public class PurchaseOutcome implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String optionName;
    private final long quantity;
    private final double sharesCost;
    private final double commission;

    PurchaseOutcome(String optionName, long quantity, double sharesCost, double commission) {
        this.optionName = optionName;
        this.quantity = quantity;
        this.sharesCost = sharesCost;
        this.commission = commission;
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

    public double getCommission() {
        return commission;
    }
}
