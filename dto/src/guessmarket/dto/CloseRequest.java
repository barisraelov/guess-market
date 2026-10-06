package guessmarket.dto;

import java.io.Serializable;

/**
 * JSON body for closing an event. The event id travels in the URL.
 */
public final class CloseRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private int winningOptionNumber;

    public CloseRequest() {
    }

    public CloseRequest(int winningOptionNumber) {
        this.winningOptionNumber = winningOptionNumber;
    }

    public int getWinningOptionNumber() {
        return winningOptionNumber;
    }

    public void setWinningOptionNumber(int winningOptionNumber) {
        this.winningOptionNumber = winningOptionNumber;
    }
}
