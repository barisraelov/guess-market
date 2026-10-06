package guessmarket.dto;

import java.io.Serializable;

/**
 * JSON body for placing an order-book order. The event id travels in the URL.
 */
public final class PlaceOrderRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private int optionNumber;
    private SideDTO side;
    private long quantity;
    private long priceCents;

    public PlaceOrderRequest() {
    }

    public PlaceOrderRequest(int optionNumber, SideDTO side, long quantity, long priceCents) {
        this.optionNumber = optionNumber;
        this.side = side;
        this.quantity = quantity;
        this.priceCents = priceCents;
    }

    public int getOptionNumber() {
        return optionNumber;
    }

    public void setOptionNumber(int optionNumber) {
        this.optionNumber = optionNumber;
    }

    public SideDTO getSide() {
        return side;
    }

    public void setSide(SideDTO side) {
        this.side = side;
    }

    public long getQuantity() {
        return quantity;
    }

    public void setQuantity(long quantity) {
        this.quantity = quantity;
    }

    public long getPriceCents() {
        return priceCents;
    }

    public void setPriceCents(long priceCents) {
        this.priceCents = priceCents;
    }
}
