package guessmarket.dto;

import java.io.Serializable;

/**
 * What one user holds of one option, including what it cost and what it is currently worth.
 *
 * <p>{@link #getValueCents()} is {@code null} when no reference price exists yet, which the
 * screens must display as N/A rather than as zero.</p>
 */
public final class HoldingDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String optionName;
    private final long shares;
    private final long totalPaidCents;
    private final long totalCommissionCents;
    private final Long valueCents;

    public HoldingDTO(String optionName,
                      long shares,
                      long totalPaidCents,
                      long totalCommissionCents,
                      Long valueCents) {
        this.optionName = optionName;
        this.shares = shares;
        this.totalPaidCents = totalPaidCents;
        this.totalCommissionCents = totalCommissionCents;
        this.valueCents = valueCents;
    }

    public String getOptionName() {
        return optionName;
    }

    public long getShares() {
        return shares;
    }

    public long getTotalPaidCents() {
        return totalPaidCents;
    }

    public long getTotalCommissionCents() {
        return totalCommissionCents;
    }

    /** Mark-to-market value of the holding, or {@code null} when there is no reference price. */
    public Long getValueCents() {
        return valueCents;
    }
}
