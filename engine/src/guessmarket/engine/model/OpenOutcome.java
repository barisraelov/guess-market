package guessmarket.engine.model;

/**
 * What happened when a market maker opened his event.
 *
 * <p>The two mint figures only mean anything for an order book event. An LMSR event creates
 * no shares on opening: the market maker's payment is the subsidy that lets the cost curve
 * quote a price at all.</p>
 */
public class OpenOutcome {

    private final int eventId;
    private final String eventName;
    private final long fundedCents;
    private final long pairsMinted;
    private final long remainderCents;

    public OpenOutcome(int eventId, String eventName, long fundedCents, long pairsMinted, long remainderCents) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.fundedCents = fundedCents;
        this.pairsMinted = pairsMinted;
        this.remainderCents = remainderCents;
    }

    public int getEventId() {
        return eventId;
    }

    public String getEventName() {
        return eventName;
    }

    /** What the market maker paid into the event account. */
    public long getFundedCents() {
        return fundedCents;
    }

    /** Pairs of shares the market maker received, one per base value. */
    public long getPairsMinted() {
        return pairsMinted;
    }

    /**
     * The part of the opening investment that did not buy a whole pair.
     *
     * <p>It stays in the event account and comes back to the market maker when the event is
     * decided. It can only be non-zero when the investment named in the file does not divide
     * evenly by the base value.</p>
     */
    public long getRemainderCents() {
        return remainderCents;
    }
}
