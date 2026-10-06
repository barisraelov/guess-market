package guessmarket.dto;

import java.io.Serializable;

/**
 * The outcome of a purchase: how the payment broke down, plus the resulting state.
 */
public final class PurchaseResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String optionName;
    private long quantity;
    private long costCents;
    private long commissionCents;
    private boolean buyerNowBlocked;
    private EventDetailsDTO eventAfterPurchase;
    private UserSummaryDTO buyerAfterPurchase;

    public PurchaseResultDTO() {
    }

    public PurchaseResultDTO(String optionName,
                             long quantity,
                             long costCents,
                             long commissionCents,
                             boolean buyerNowBlocked,
                             EventDetailsDTO eventAfterPurchase,
                             UserSummaryDTO buyerAfterPurchase) {
        this.optionName = optionName;
        this.quantity = quantity;
        this.costCents = costCents;
        this.commissionCents = commissionCents;
        this.buyerNowBlocked = buyerNowBlocked;
        this.eventAfterPurchase = eventAfterPurchase;
        this.buyerAfterPurchase = buyerAfterPurchase;
    }

    public String getOptionName() {
        return optionName;
    }

    public long getQuantity() {
        return quantity;
    }

    public long getCostCents() {
        return costCents;
    }

    public long getCommissionCents() {
        return commissionCents;
    }

    public double getSharesCost() {
        return costCents / 100.0;
    }

    public double getCommissionPaid() {
        return commissionCents / 100.0;
    }

    public double getTotalPaid() {
        return (costCents + commissionCents) / 100.0;
    }

    public boolean isBuyerNowBlocked() {
        return buyerNowBlocked;
    }

    public EventDetailsDTO getEventAfterPurchase() {
        return eventAfterPurchase;
    }

    public UserSummaryDTO getBuyerAfterPurchase() {
        return buyerAfterPurchase;
    }
}
