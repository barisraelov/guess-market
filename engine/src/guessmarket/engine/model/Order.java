package guessmarket.engine.model;

import guessmarket.engine.money.Cents;

import java.io.Serial;
import java.io.Serializable;

/**
 * A single order sitting in, or on its way into, an order book.
 *
 * <p>The sequence number is what makes "first come, first served" work: within one price
 * level orders are executed in the order they arrived, so two users quoting the same price
 * are separated by nothing but their place in the queue.</p>
 */
public class Order implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final long id;
    private final long sequenceNumber;
    private final String userName;
    private final String userKey;
    private final Side side;
    private final int optionIndex;
    private final long originalQuantity;
    private final long priceCents;

    private long remainingQuantity;

    public Order(long id,
                 long sequenceNumber,
                 String userName,
                 Side side,
                 int optionIndex,
                 long quantity,
                 long priceCents) {
        this.id = id;
        this.sequenceNumber = sequenceNumber;
        this.userName = Names.display(userName);
        this.userKey = Names.key(userName);
        this.side = side;
        this.optionIndex = optionIndex;
        this.originalQuantity = quantity;
        this.remainingQuantity = quantity;
        this.priceCents = priceCents;
    }

    public long getId() {
        return id;
    }

    public long getSequenceNumber() {
        return sequenceNumber;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserKey() {
        return userKey;
    }

    public Side getSide() {
        return side;
    }

    public int getOptionIndex() {
        return optionIndex;
    }

    public long getOriginalQuantity() {
        return originalQuantity;
    }

    public long getRemainingQuantity() {
        return remainingQuantity;
    }

    public long getFilledQuantity() {
        return Cents.minus(originalQuantity, remainingQuantity);
    }

    public long getPriceCents() {
        return priceCents;
    }

    public boolean isFullyFilled() {
        return remainingQuantity == 0L;
    }

    void reduceBy(long quantity) {
        if (quantity > remainingQuantity) {
            throw new IllegalStateException("order " + id + " has only " + remainingQuantity
                    + " share(s) left but was asked to fill " + quantity);
        }
        remainingQuantity = Cents.minus(remainingQuantity, quantity);
    }
}
