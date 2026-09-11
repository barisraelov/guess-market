package guessmarket.engine.model;

import guessmarket.engine.money.Cents;

import java.io.Serial;
import java.io.Serializable;

/**
 * One of the two possible outcomes of an event, together with how many of its shares have
 * ever come into existence.
 *
 * <p>The count only ever goes up. On an LMSR event it is the number of shares users have
 * bought from the market; on an order book event it is the number that have been minted,
 * whether by the market maker at the start or by two users between them later. Reselling a
 * share moves it between holders but does not create or destroy one, so it leaves this
 * number alone.</p>
 *
 * <p>That makes it exactly the right basis for the closing payout, and it is also what the
 * screens mean by "total shares bought for each option" once an event is decided - a figure
 * that has to survive settlement, which the individual holdings do not.</p>
 */
public class EventOption implements Serializable {

    @Serial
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
        sharesBought = Cents.plus(sharesBought, quantity);
    }
}
