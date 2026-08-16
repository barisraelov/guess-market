package guessmarket.engine.model;

import java.io.Serializable;

/**
 * One of the two possible outcomes of an event, together with how many of its shares the
 * market has absorbed so far.
 */
public class EventOption implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String name;
    private long sharesBought;

    public EventOption(String name) {
        this.name = name;
        this.sharesBought = 0L;
    }

    public String getName() {
        return name;
    }

    public long getSharesBought() {
        return sharesBought;
    }

    void addShares(long quantity) {
        sharesBought += quantity;
    }
}
