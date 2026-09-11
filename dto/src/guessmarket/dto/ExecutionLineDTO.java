package guessmarket.dto;

import java.io.Serializable;

/**
 * One fill or mint that came out of submitting an order, described from the submitter's
 * point of view.
 */
public final class ExecutionLineDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final TradeKindDTO kind;
    private final String optionName;
    private final boolean acquiredShares;
    private final long quantity;
    private final long priceCents;
    private final long amountCents;
    private final long commissionCents;
    private final String counterpartyName;

    public ExecutionLineDTO(TradeKindDTO kind,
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

    public TradeKindDTO getKind() {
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
