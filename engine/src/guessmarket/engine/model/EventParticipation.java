package guessmarket.engine.model;

import guessmarket.engine.money.Cents;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One user's involvement in one event: what he holds, what he traded, and the net effect on
 * his pocket.
 *
 * <p>A participation is created the moment a user first acts on the event - which per the
 * specification includes submitting an order that never executes - and it survives even if
 * he later sells everything, because his history is still part of the event's record.</p>
 *
 * <p>The two cash totals are what the profit and loss figure is built from. Every cent the
 * user puts into this event is added to one of them and every cent he takes out to the
 * other, so their difference is his true result on the event whatever role he played in
 * it, market maker included.</p>
 */
public class EventParticipation implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String userName;
    private final String userKey;
    private final OptionHolding[] holdings;
    private final List<TradeRecord> trades;

    private long cashInCents;
    private long cashOutCents;

    EventParticipation(String userName, int optionCount) {
        this.userName = userName;
        this.userKey = Names.key(userName);
        this.holdings = new OptionHolding[optionCount];
        for (int i = 0; i < optionCount; i++) {
            this.holdings[i] = new OptionHolding();
        }
        this.trades = new ArrayList<>();
    }

    public String getUserName() {
        return userName;
    }

    public String getUserKey() {
        return userKey;
    }

    public OptionHolding getHolding(int optionIndex) {
        return holdings[optionIndex];
    }

    public int getOptionCount() {
        return holdings.length;
    }

    /** This user's trades in this event, oldest first. */
    public List<TradeRecord> getTrades() {
        return Collections.unmodifiableList(trades);
    }

    /** This user's trades in this event, most recent first, as the screens display them. */
    public List<TradeRecord> getTradesLatestFirst() {
        List<TradeRecord> reversed = new ArrayList<>(trades);
        Collections.reverse(reversed);
        return Collections.unmodifiableList(reversed);
    }

    public long getCashInCents() {
        return cashInCents;
    }

    public long getCashOutCents() {
        return cashOutCents;
    }

    /**
     * Profit or loss on this event: everything taken out less everything put in.
     *
     * <p>While the event is still running this is only the realised part, because shares
     * still held have not been redeemed yet. Once the event is decided it is the final
     * result.</p>
     */
    public long getNetCashFlowCents() {
        return Cents.minus(cashInCents, cashOutCents);
    }

    /** Whether this user holds anything at all in this event. */
    public boolean holdsShares() {
        for (OptionHolding holding : holdings) {
            if (holding.getShares() > 0L) {
                return true;
            }
        }
        return false;
    }

    void addBought(int optionIndex, long quantity, long paidCents, long commissionCents) {
        holdings[optionIndex].addBought(quantity, paidCents, commissionCents);
    }

    void addCommission(int optionIndex, long commissionCents) {
        holdings[optionIndex].addCommission(commissionCents);
    }

    void removeSold(int optionIndex, long quantity) {
        holdings[optionIndex].removeSold(quantity);
    }

    void settleHoldings() {
        for (OptionHolding holding : holdings) {
            holding.settle();
        }
    }

    void paid(long amountCents) {
        cashOutCents = Cents.plus(cashOutCents, amountCents);
    }

    void received(long amountCents) {
        cashInCents = Cents.plus(cashInCents, amountCents);
    }

    TradeRecord record(TradeKind kind,
                       String optionName,
                       int optionIndex,
                       boolean buy,
                       long quantity,
                       long amountCents,
                       long commissionCents,
                       Long pricePerShareCents,
                       String counterpartyName) {
        TradeRecord record = new TradeRecord(trades.size() + 1, kind, optionName, optionIndex, buy,
                quantity, amountCents, commissionCents, pricePerShareCents, counterpartyName);
        trades.add(record);
        return record;
    }
}
