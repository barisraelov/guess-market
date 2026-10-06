package guessmarket.dto;

import java.io.Serializable;

/**
 * A read-only snapshot of a single event option: its current market value and how many
 * shares of it have been bought so far.
 */
public final class OptionStateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private double currentValue;
    private long sharesBought;

    public OptionStateDTO() {
    }

    public OptionStateDTO(String name, double currentValue, long sharesBought) {
        this.name = name;
        this.currentValue = currentValue;
        this.sharesBought = sharesBought;
    }

    public String getName() {
        return name;
    }

    /** The option value in the range 0..1. */
    public double getCurrentValue() {
        return currentValue;
    }

    public long getSharesBought() {
        return sharesBought;
    }
}
