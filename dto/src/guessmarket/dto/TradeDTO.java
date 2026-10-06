package guessmarket.dto;

import java.io.Serializable;

/**
 * One line of trading history, used both on the event screen and on the user screen.
 */
public final class TradeDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int sequenceNumber;
    private TradeKindDTO kind;
    private String optionName;
    private boolean buy;
    private long quantity;
    private long amountCents;
    private long commissionCents;
    private Long pricePerShareCents;
    private String counterpartyName;

    public TradeDTO() {
    }

    public TradeDTO(int sequenceNumber,
                    TradeKindDTO kind,
                    String optionName,
                    boolean buy,
                    long quantity,
                    long amountCents,
                    long commissionCents,
                    Long pricePerShareCents,
                    String counterpartyName) {
        this.sequenceNumber = sequenceNumber;
        this.kind = kind;
        this.optionName = optionName;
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

    public TradeKindDTO getKind() {
        return kind;
    }

    public String getOptionName() {
        return optionName;
    }

    public boolean isBuy() {
        return buy;
    }

    public long getQuantity() {
        return quantity;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public long getCommissionCents() {
        return commissionCents;
    }

    public Long getPricePerShareCents() {
        return pricePerShareCents;
    }

    public String getCounterpartyName() {
        return counterpartyName;
    }
}
