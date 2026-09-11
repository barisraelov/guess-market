package guessmarket.engine.model;

/**
 * One execution that came out of submitting an order, described from the point of view of
 * the user who submitted it.
 */
public class ExecutionLine {

    private final TradeKind kind;
    private final String optionName;
    private final boolean acquiredShares;
    private final long quantity;
    private final long priceCents;
    private final long amountCents;
    private final long commissionCents;
    private final String counterpartyName;

    public ExecutionLine(TradeKind kind,
                         String optionName,
                         boolean acquiredShares,
                         long quantity,
                         long priceCents,
                         long amountCents,
                         long commissionCents,
                         String counterpartyName) {
        this.kind = kind;
        this.optionName = optionName;
        this.acquiredShares = acquiredShares;
        this.quantity = quantity;
        this.priceCents = priceCents;
        this.amountCents = amountCents;
        this.commissionCents = commissionCents;
        this.counterpartyName = counterpartyName;
    }

    public TradeKind getKind() {
        return kind;
    }

    public String getOptionName() {
        return optionName;
    }

    public boolean isAcquiredShares() {
        return acquiredShares;
    }

    public long getQuantity() {
        return quantity;
    }

    public long getPriceCents() {
        return priceCents;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public long getCommissionCents() {
        return commissionCents;
    }

    public String getCounterpartyName() {
        return counterpartyName;
    }
}
