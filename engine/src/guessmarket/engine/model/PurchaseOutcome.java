package guessmarket.engine.model;

/**
 * What one LMSR purchase cost and what it bought.
 */
public class PurchaseOutcome {

    private final int eventId;
    private final String optionName;
    private final int optionIndex;
    private final long quantity;
    private final long costCents;
    private final long commissionCents;
    private final boolean buyerNowBlocked;

    public PurchaseOutcome(int eventId,
                           String optionName,
                           int optionIndex,
                           long quantity,
                           long costCents,
                           long commissionCents,
                           boolean buyerNowBlocked) {
        this.eventId = eventId;
        this.optionName = optionName;
        this.optionIndex = optionIndex;
        this.quantity = quantity;
        this.costCents = costCents;
        this.commissionCents = commissionCents;
        this.buyerNowBlocked = buyerNowBlocked;
    }

    public int getEventId() {
        return eventId;
    }

    public String getOptionName() {
        return optionName;
    }

    public int getOptionIndex() {
        return optionIndex;
    }

    public long getQuantity() {
        return quantity;
    }

    /** What the shares themselves cost, before commission. */
    public long getCostCents() {
        return costCents;
    }

    public long getCommissionCents() {
        return commissionCents;
    }

    public long getTotalChargedCents() {
        return costCents + commissionCents;
    }

    /** Whether this purchase is what pushed the buyer into overdraft and got him blocked. */
    public boolean isBuyerNowBlocked() {
        return buyerNowBlocked;
    }
}
