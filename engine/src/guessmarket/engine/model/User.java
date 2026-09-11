package guessmarket.engine.model;

import guessmarket.engine.money.Cents;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * A single account holder.
 *
 * <p>A user owns cash, may be the market maker of any number of events, and remembers every
 * movement through his account so the statement can be replayed. Holdings are not kept here
 * but on the event, because the event is what needs to answer "who is participating in me".</p>
 *
 * <p>A user who is allowed to go into overdraft is blocked from then on, which is what the
 * exercise asks for: the overdraft itself must be permitted and reported, and the user is
 * barred from acting afterwards.</p>
 */
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String name;
    private final String key;
    private final long initialCashCents;
    private final Set<Integer> marketMakerEventIds;
    private final List<AccountEntry> ledger;

    private long cashCents;
    private boolean blocked;

    public User(String name, long initialCashCents) {
        this.name = Names.display(name);
        this.key = Names.key(name);
        this.initialCashCents = initialCashCents;
        this.cashCents = initialCashCents;
        this.blocked = false;
        this.marketMakerEventIds = new LinkedHashSet<>();
        this.ledger = new ArrayList<>();
        this.ledger.add(new AccountEntry(1, "Opening balance", initialCashCents, initialCashCents));
    }

    /** The name exactly as it appeared in the file, trimmed. */
    public String getName() {
        return name;
    }

    /** The name in the form used for comparison and lookup. */
    public String getKey() {
        return key;
    }

    public long getInitialCashCents() {
        return initialCashCents;
    }

    public long getCashCents() {
        return cashCents;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public boolean isMarketMaker() {
        return !marketMakerEventIds.isEmpty();
    }

    public boolean isMarketMakerOf(int eventId) {
        return marketMakerEventIds.contains(eventId);
    }

    public Set<Integer> getMarketMakerEventIds() {
        return Collections.unmodifiableSet(marketMakerEventIds);
    }

    public List<AccountEntry> getLedger() {
        return Collections.unmodifiableList(ledger);
    }

    void addMarketMakerEvent(int eventId) {
        marketMakerEventIds.add(eventId);
    }

    /** Money arriving: a sale, a payout, or a commission earned as market maker. */
    void credit(long amountCents, String reason) {
        if (amountCents == 0L) {
            return;
        }
        cashCents = Cents.plus(cashCents, amountCents);
        record(reason, amountCents);
    }

    /** Money leaving: a purchase, a commission, or an investment into an event. */
    void debit(long amountCents, String reason) {
        if (amountCents == 0L) {
            return;
        }
        cashCents = Cents.minus(cashCents, amountCents);
        record(reason, -amountCents);
    }

    void block() {
        blocked = true;
    }

    private void record(String reason, long delta) {
        ledger.add(new AccountEntry(ledger.size() + 1, reason, delta, cashCents));
    }
}
