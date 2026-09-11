package guessmarket.engine.model;

/**
 * The four headline numbers of one order book, as the event screen has to show them.
 *
 * <p>Any of them can legitimately be missing: there is no last traded price until something
 * trades, and no mid or spread unless both sides of the book have an order in them. Missing
 * is represented as {@code null} rather than as zero, because zero is a price and "we do not
 * know" is not.</p>
 */
public class BookStatistics {

    private final Long lastTradedPriceCents;
    private final Long bestBidCents;
    private final Long bestAskCents;
    private final Long midPriceCents;
    private final Long spreadCents;

    public BookStatistics(Long lastTradedPriceCents,
                          Long bestBidCents,
                          Long bestAskCents,
                          Long midPriceCents,
                          Long spreadCents) {
        this.lastTradedPriceCents = lastTradedPriceCents;
        this.bestBidCents = bestBidCents;
        this.bestAskCents = bestAskCents;
        this.midPriceCents = midPriceCents;
        this.spreadCents = spreadCents;
    }

    /** The price the most recent trade went through at, or {@code null} if nothing has traded. */
    public Long getLastTradedPriceCents() {
        return lastTradedPriceCents;
    }

    /** The highest price anybody is currently willing to pay. */
    public Long getBestBidCents() {
        return bestBidCents;
    }

    /** The lowest price anybody is currently willing to accept. */
    public Long getBestAskCents() {
        return bestAskCents;
    }

    /** Half way between the best bid and the best ask. */
    public Long getMidPriceCents() {
        return midPriceCents;
    }

    /** The gap between the two sides - an indication of how liquid the option is. */
    public Long getSpreadCents() {
        return spreadCents;
    }
}
