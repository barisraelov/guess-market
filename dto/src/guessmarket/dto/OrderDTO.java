package guessmarket.dto;

import java.io.Serializable;

/**
 * One resting order, as the order-book screen shows it.
 */
public final class OrderDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;
    private String userName;
    private SideDTO side;
    private String optionName;
    private long remainingQuantity;
    private long originalQuantity;
    private long priceCents;

    public OrderDTO() {
    }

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
