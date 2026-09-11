package guessmarket.engine.model;

import java.io.Serial;
import java.io.Serializable;

/**
 * One line of trading history: what was bought or sold, how much of it, what it cost and
 * what commission went with it.
 *
 * <p>Both trading mechanisms write these, so the history of an LMSR event and the history of
 * an order book event can be displayed by the same code. The per-share price is meaningful
 * only for the order book, where every order carries one; LMSR charges the integral of a
 * cost curve rather than a flat price per share, so it leaves that field empty.</p>
 */
public class TradeRecord implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final int sequenceNumber;
    private final TradeKind kind;
    private final String optionName;
    private final int optionIndex;
    private final boolean buy;
    private final long quantity;
    private final long amountCents;
    private final long commissionCents;
    private final Long pricePerShareCents;
    private final String counterpartyName;

    public TradeRecord(int sequenceNumber,
                       TradeKind kind,
                       String optionName,
                       int optionIndex,
                       boolean buy,
                       long quantity,
                       long amountCents,
                       long commissionCents,
                       Long pricePerShareCents,
                       String counterpartyName) {
        this.sequenceNumber = sequenceNumber;
        this.kind = kind;
        this.optionName = optionName;
        this.optionIndex = optionIndex;
        this.buy = buy;
        this.quantity = quantity;
        this.amountCents = amountCents;
        this.commissionCents = commissionCents;
        this.pricePerShareCents = pricePerShareCents;
        this.counterpartyName = counterpartyName;
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public TradeKind getKind() {
        return kind;
    }

    public String getOptionName() {
        return optionName;
    }

    public int getOptionIndex() {
        return optionIndex;
    }

    /** {@code true} when the owner of this record acquired shares, {@code false} when he gave them up. */
    public boolean isBuy() {
        return buy;
    }

    public long getQuantity() {
        return quantity;
    }

    /** What changed hands in total: paid when buying, received when selling. */
    public long getAmountCents() {
        return amountCents;
    }

    public long getCommissionCents() {
        return commissionCents;
    }

    /** The agreed price of a single share, or {@code null} for an LMSR purchase. */
    public Long getPricePerShareCents() {
        return pricePerShareCents;
    }

    /** The other side of the trade, or {@code null} when there was none. */
    public String getCounterpartyName() {
        return counterpartyName;
    }
}
