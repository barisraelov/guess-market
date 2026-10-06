package guessmarket.dto;

import java.io.Serializable;

/**
 * A one-line snapshot of a user, for the users table.
 */
public final class UserSummaryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private long cashCents;
    private long initialCashCents;
    private boolean blocked;
    private boolean marketMaker;
    private int marketMakerEventCount;

    public UserSummaryDTO() {
    }

    public UserSummaryDTO(String name,
                          long cashCents,
                          long initialCashCents,
                          boolean blocked,
                          boolean marketMaker,
                          int marketMakerEventCount) {
        this.name = name;
        this.cashCents = cashCents;
        this.initialCashCents = initialCashCents;
        this.blocked = blocked;
        this.marketMaker = marketMaker;
        this.marketMakerEventCount = marketMakerEventCount;
    }

    public String getName() {
        return name;
    }

    public long getCashCents() {
        return cashCents;
    }

    public long getInitialCashCents() {
        return initialCashCents;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public boolean isMarketMaker() {
        return marketMaker;
    }

    public int getMarketMakerEventCount() {
        return marketMakerEventCount;
    }
}
