package guessmarket.dto;

import java.io.Serializable;

/**
 * LAST, BID, ASK, MID and SPREAD of one option. Any of them may be missing.
 */
public final class BookStatsDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long lastCents;
    private final Long bidCents;
    private final Long askCents;
    private final Long midCents;
    private final Long spreadCents;

    public BookStatsDTO(Long lastCents, Long bidCents, Long askCents, Long midCents, Long spreadCents) {
        this.lastCents = lastCents;
        this.bidCents = bidCents;
        this.askCents = askCents;
        this.midCents = midCents;
        this.spreadCents = spreadCents;
    }

    public Long getLastCents() {
        return lastCents;
    }

    public Long getBidCents() {
        return bidCents;
    }

    public Long getAskCents() {
        return askCents;
    }

    public Long getMidCents() {
        return midCents;
    }

    public Long getSpreadCents() {
        return spreadCents;
    }
}
