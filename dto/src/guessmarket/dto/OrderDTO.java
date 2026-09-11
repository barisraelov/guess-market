package guessmarket.dto;

import java.io.Serializable;

/**
 * One resting order, as the order-book screen shows it.
 */
public final class OrderDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final long id;
    private final String userName;
    private final SideDTO side;
    private final String optionName;
    private final long remainingQuantity;
    private final long originalQuantity;
    private final long priceCents;

    public OrderDTO(long id,
                    String userName,
                    SideDTO side,
                    String optionName,
                    long remainingQuantity,
                    long originalQuantity,
                    long priceCents) {
        this.id = id;
        this.userName = userName;
        this.side = side;
        this.optionName = optionName;
        this.remainingQuantity = remainingQuantity;
        this.originalQuantity = originalQuantity;
        this.priceCents = priceCents;
    }

    public long getId() {
        return id;
    }

    public String getUserName() {
        return userName;
    }

    public SideDTO getSide() {
        return side;
    }

    public String getOptionName() {
        return optionName;
    }

    public long getRemainingQuantity() {
        return remainingQuantity;
    }

    public long getOriginalQuantity() {
        return originalQuantity;
    }

    public long getPriceCents() {
        return priceCents;
    }
}
