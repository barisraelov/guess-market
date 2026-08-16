package guessmarket.dto;

import java.io.Serializable;

/**
 * Carries everything the engine needs in order to execute a purchase, so that the engine
 * API does not grow a long argument list.
 *
 * <p>Both the event and the option are identified by the 1-based position the user picked
 * from the list the engine itself produced.</p>
 */
public final class PurchaseRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int eventId;
    private final int optionNumber;
    private final long quantity;

    public PurchaseRequestDTO(int eventId, int optionNumber, long quantity) {
        this.eventId = eventId;
        this.optionNumber = optionNumber;
        this.quantity = quantity;
    }

    public int getEventId() {
        return eventId;
    }

    /** The 1-based index of the chosen option within the event. */
    public int getOptionNumber() {
        return optionNumber;
    }

    public long getQuantity() {
        return quantity;
    }
}
