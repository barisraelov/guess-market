package guessmarket.engine.model;

import guessmarket.engine.money.Cents;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * The order book of a single option: the buy orders and the sell orders currently resting in
 * it, each side kept in the order it will be executed in.
 *
 * <p>Bids are sorted by the highest price first and asks by the lowest, and within one price
 * level by arrival. That single ordering is what gives the matching engine its rule for
 * free: whichever side you walk, you always take the order at the front.</p>
 */
public class OrderBook implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Best bid first: highest price, then whoever got there first. */
    private static final Comparator<Order> BID_ORDER =
            Comparator.comparingLong(Order::getPriceCents).reversed()
                    .thenComparingLong(Order::getSequenceNumber);

    /** Best ask first: lowest price, then whoever got there first. */
    private static final Comparator<Order> ASK_ORDER =
            Comparator.comparingLong(Order::getPriceCents)
                    .thenComparingLong(Order::getSequenceNumber);

    private final int optionIndex;
    private final List<Order> bids;
    private final List<Order> asks;

    private Long lastTradedPriceCents;

    public OrderBook(int optionIndex) {
        this.optionIndex = optionIndex;
        this.bids = new ArrayList<>();
        this.asks = new ArrayList<>();
    }

    public int getOptionIndex() {
        return optionIndex;
    }

    /** The resting buy orders, best price first. */
    public List<Order> getBids() {
        return Collections.unmodifiableList(bids);
    }

    /** The resting sell orders, best price first. */
    public List<Order> getAsks() {
        return Collections.unmodifiableList(asks);
    }

    public List<Order> getRestingOrders() {
        List<Order> all = new ArrayList<>(bids);
        all.addAll(asks);
        return Collections.unmodifiableList(all);
    }

    public Long getLastTradedPriceCents() {
        return lastTradedPriceCents;
    }

    public Long getBestBidCents() {
        return bids.isEmpty() ? null : bids.get(0).getPriceCents();
    }

    public Long getBestAskCents() {
        return asks.isEmpty() ? null : asks.get(0).getPriceCents();
    }

    public BookStatistics getStatistics() {
        Long bestBid = getBestBidCents();
        Long bestAsk = getBestAskCents();
        Long mid = null;
        Long spread = null;
        if (bestBid != null && bestAsk != null) {
            mid = Cents.midPoint(bestBid, bestAsk);
            spread = Cents.minus(bestAsk, bestBid);
        }
        return new BookStatistics(lastTradedPriceCents, bestBid, bestAsk, mid, spread);
    }

    /** How many shares of this option the user has committed to resting sell orders. */
    public long getSharesLockedForSaleBy(String userKey) {
        long locked = 0L;
        for (Order ask : asks) {
            if (ask.getUserKey().equals(userKey)) {
                locked = Cents.plus(locked, ask.getRemainingQuantity());
            }
        }
        return locked;
    }

    public Order findRestingOrder(long orderId) {
        for (Order order : getRestingOrders()) {
            if (order.getId() == orderId) {
                return order;
            }
        }
        return null;
    }

    void rest(Order order) {
        if (order.getSide() == Side.BUY) {
            bids.add(order);
            bids.sort(BID_ORDER);
        } else {
            asks.add(order);
            asks.sort(ASK_ORDER);
        }
    }

    void noteTradedPrice(long priceCents) {
        lastTradedPriceCents = priceCents;
    }

    void removeFullyFilled() {
        bids.removeIf(Order::isFullyFilled);
        asks.removeIf(Order::isFullyFilled);
    }

    boolean remove(Order order) {
        return bids.remove(order) || asks.remove(order);
    }

    /** Cancels every resting order belonging to one user, returning what was cancelled. */
    List<Order> cancelAllBy(String userKey) {
        List<Order> cancelled = new ArrayList<>();
        for (Order order : getRestingOrders()) {
            if (order.getUserKey().equals(userKey)) {
                cancelled.add(order);
            }
        }
        bids.removeAll(cancelled);
        asks.removeAll(cancelled);
        return cancelled;
    }

    /** Cancels the whole book, returning what was cancelled. */
    List<Order> cancelEverything() {
        List<Order> cancelled = new ArrayList<>(getRestingOrders());
        bids.clear();
        asks.clear();
        return cancelled;
    }
}
