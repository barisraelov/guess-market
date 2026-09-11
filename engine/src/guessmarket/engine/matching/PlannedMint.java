package guessmarket.engine.matching;

import guessmarket.engine.model.Order;

/**
 * One intended mint of brand new shares between two buyers on opposite options.
 *
 * <p>The order that was already waiting is honoured at exactly the price it asked for, and
 * the incoming order pays whatever is left to complete the base value. Because the pair was
 * only eligible if the two prices already summed to at least the base value, that completing
 * price is never worse than what the incoming order offered, and is often better.</p>
 */
public final class PlannedMint {

    private final Order restingOrder;
    private final long quantity;
    private final long restingPriceCents;
    private final long incomingPriceCents;

    PlannedMint(Order restingOrder, long quantity, long restingPriceCents, long incomingPriceCents) {
        this.restingOrder = restingOrder;
        this.quantity = quantity;
        this.restingPriceCents = restingPriceCents;
        this.incomingPriceCents = incomingPriceCents;
    }

    /** The order that was already in the book, on the opposite option. */
    public Order getRestingOrder() {
        return restingOrder;
    }

    public long getQuantity() {
        return quantity;
    }

    /** What the resting buyer pays per share: exactly his own quoted price. */
    public long getRestingPriceCents() {
        return restingPriceCents;
    }

    /** What the incoming buyer pays per share: the remainder of the base value. */
    public long getIncomingPriceCents() {
        return incomingPriceCents;
    }
}
