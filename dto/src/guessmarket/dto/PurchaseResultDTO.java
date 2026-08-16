package guessmarket.dto;

import java.io.Serializable;

/**
 * The outcome of a purchase: how the payment broke down, plus the resulting state of the
 * event so the caller does not need a second round trip to display it.
 */
public final class PurchaseResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String optionName;
    private final long quantity;
    private final double sharesCost;
    private final double commissionPaid;
    private final EventDetailsDTO eventAfterPurchase;

    public PurchaseResultDTO(String optionName,
                             long quantity,
                             double sharesCost,
                             double commissionPaid,
                             EventDetailsDTO eventAfterPurchase) {
        this.optionName = optionName;
        this.quantity = quantity;
        this.sharesCost = sharesCost;
        this.commissionPaid = commissionPaid;
        this.eventAfterPurchase = eventAfterPurchase;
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

    public double getTotalPaid() {
        return sharesCost + commissionPaid;
    }

    public EventDetailsDTO getEventAfterPurchase() {
        return eventAfterPurchase;
    }
}
