package guessmarket.engine.matching;

import guessmarket.engine.model.Order;

/**
 * One intended execution against an order already resting in the book.
 *
 * <p>The price is always the resting order's own price, never the incoming order's. The
 * incoming order is the aggressor: it accepted what was on offer, so it gets what was on
 * offer, which for a buyer means paying no more than he was willing to and for a seller
 * means receiving no less.</p>
 */
public final class PlannedFill {

    private final Order restingOrder;
    private final long quantity;
    private final long executionPriceCents;
    private final boolean incomingIsBuyer;

    PlannedFill(Order restingOrder, long quantity, long executionPriceCents, boolean incomingIsBuyer) {
        this.restingOrder = restingOrder;
        this.quantity = quantity;
        this.executionPriceCents = executionPriceCents;
        this.incomingIsBuyer = incomingIsBuyer;
    }

    public Order getRestingOrder() {
        return restingOrder;
    }

    public long getQuantity() {
        return quantity;
    }

    public long getExecutionPriceCents() {
        return executionPriceCents;
    }

    public boolean isIncomingBuyer() {
        return incomingIsBuyer;
    }
}
