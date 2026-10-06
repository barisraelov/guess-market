package guessmarket.engine.model;

import guessmarket.engine.exception.EventNotTradeableException;
import guessmarket.engine.exception.EventStatusTransitionException;
import guessmarket.engine.exception.InsufficientFundsException;
import guessmarket.engine.exception.InvalidSelectionException;
import guessmarket.engine.exception.NotMarketMakerException;
import guessmarket.engine.exception.UserBlockedException;
import guessmarket.engine.money.Cents;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A single tradeable event: its options, its money, its participants and its lifecycle.
 *
 * <p>Everything that changes state lives in this package, and every mutator here is package
 * private. That is deliberate. Moving money is never a one-sided operation - a purchase
 * debits a buyer, credits a seller or an event account, and pays a commission to a market
 * maker - so if the pieces could be moved individually from outside, a caller could leave
 * the books unbalanced. The service layer above decides <em>whether</em> something may
 * happen; only the model gets to carry it out.</p>
 *
 * <p>What the two mechanisms share is gathered here: the lifecycle, the participants, the
 * commission rules and settlement. What differs - how opening is funded and how shares come
 * into being - is left to the subclasses.</p>
 */
public abstract class GuessEvent implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** No single order may be larger than this, so that price times quantity cannot overflow. */
    public static final long MAX_ORDER_QUANTITY = 1_000_000_000L;

    private final int id;
    private final String name;
    private final String description;
    private final int commissionPercent;
    private final CommissionType commissionType;
    private final List<EventOption> options;
    private final EventAccount account;
    private final Map<String, EventParticipation> participations;

    private final List<TradeRecord> history;

    private EventStatus status;
    private int winningOptionIndex;
    private String marketMakerName;
    private String marketMakerKey;

    protected GuessEvent(int id,
                         String name,
                         String description,
                         int commissionPercent,
                         CommissionType commissionType,
                         List<String> optionNames) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.commissionPercent = commissionPercent;
        this.commissionType = commissionType;
        this.options = new ArrayList<>();
        for (String optionName : optionNames) {
            this.options.add(new EventOption(optionName));
        }
        this.account = new EventAccount();
        this.participations = new LinkedHashMap<>();
        this.history = new ArrayList<>();
        this.status = EventStatus.NOT_STARTED;
        this.winningOptionIndex = -1;
    }

    public abstract EventKind getKind();

    /** What one share of the winning option is redeemed for. */
    public abstract long getPayoutPerWinningShareCents();

    /** What the market maker has to pay in order to open this event. */
    public abstract long getOpeningCostCents();

    /**
     * Puts the market maker's money into the event account and grants him whatever the
     * mechanism gives him in return. Called only after the payment has been approved.
     */
    abstract OpenOutcome fund(User marketMaker, EventParticipation marketMakerParticipation);

    /** Tears up every resting order, if this mechanism has any. */
    abstract List<Order> cancelAllRestingOrders();

    /** Tears up every resting order belonging to one user. */
    abstract List<Order> cancelRestingOrdersOf(String userKey);

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getCommissionPercent() {
        return commissionPercent;
    }

    public CommissionType getCommissionType() {
        return commissionType;
    }

    public List<EventOption> getOptions() {
        return Collections.unmodifiableList(options);
    }

    public int getOptionCount() {
        return options.size();
    }

    public EventAccount getAccount() {
        return account;
    }

    public EventStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return status == EventStatus.ACTIVE;
    }

    public boolean isClosed() {
        return status == EventStatus.CLOSED;
    }

    public String getMarketMakerName() {
        return marketMakerName;
    }

    public String getMarketMakerKey() {
        return marketMakerKey;
    }

    /** The winning option, or {@code null} until the event has been decided. */
    public EventOption getWinningOption() {
        return winningOptionIndex < 0 ? null : options.get(winningOptionIndex);
    }

    public int getWinningOptionIndex() {
        return winningOptionIndex;
    }

    /**
     * Everyone taking part in this event, in the order they first acted.
     *
     * <p>A user is in here from the moment of his first action, which per the specification
     * includes submitting an order that never executed, and he stays in even if he later
     * holds nothing.</p>
     */
    public List<EventParticipation> getParticipations() {
        return Collections.unmodifiableList(new ArrayList<>(participations.values()));
    }

    /** Event-level history, most recent first, as the event screen displays it. */
    public List<TradeRecord> getTradesLatestFirst() {
        List<TradeRecord> reversed = new ArrayList<>(history);
        Collections.reverse(reversed);
        return Collections.unmodifiableList(reversed);
    }

    public List<TradeRecord> getTrades() {
        return Collections.unmodifiableList(history);
    }

    public EventParticipation findParticipation(String userName) {
        return participations.get(Names.key(userName));
    }

    public boolean hasParticipant(String userName) {
        return participations.containsKey(Names.key(userName));
    }

    /** Total shares of one option currently held across every participant. */
    public long getSharesHeld(int optionIndex) {
        long total = 0L;
        for (EventParticipation participation : participations.values()) {
            total = Cents.plus(total, participation.getHolding(optionIndex).getShares());
        }
        return total;
    }

    /* ------------------------------------------------------------------ lifecycle */

    /**
     * Starts trading, at the market maker's expense.
     *
     * @throws NotMarketMakerException          if somebody else asks
     * @throws EventStatusTransitionException   if it is already running or already decided
     * @throws InsufficientFundsException       if the market maker cannot afford it
     */
    public OpenOutcome open(User actor) {
        requireMarketMaker(actor, "open");
        requireNotBlocked(actor);
        if (status != EventStatus.NOT_STARTED) {
            throw new EventStatusTransitionException(id, name, status, "opened");
        }

        long cost = getOpeningCostCents();
        if (cost > actor.getCashCents()) {
            throw new InsufficientFundsException(actor.getName(), cost, actor.getCashCents(),
                    "open event " + id + " (\"" + name + "\")");
        }

        EventParticipation participation = participationFor(actor);
        OpenOutcome outcome = fund(actor, participation);
        status = EventStatus.ACTIVE;
        return outcome;
    }

    /**
     * Decides the event and settles it.
     *
     * <p>Every holder of the winning option is paid the base value per share, less the
     * closing commission where the event charges one, and that commission goes to the market
     * maker. Whatever is then left in the account goes back to the market maker as well, so
     * the account finishes empty. Resting orders are torn up, and holdings are redeemed.</p>
     *
     * @param winningOptionNumber the 1-based winning option
     */
    public CloseOutcome close(User actor, int winningOptionNumber, UserRegistry users) {
        requireMarketMaker(actor, "close");
        requireNotBlocked(actor);
        if (status != EventStatus.ACTIVE) {
            throw new EventStatusTransitionException(id, name, status, "closed");
        }

        int winnerIndex = toOptionIndex(winningOptionNumber);
        ClosePlan plan = planClose(winnerIndex, users);
        return applyClose(plan, users);
    }

    private ClosePlan planClose(int winnerIndex, UserRegistry users) {
        EventOption winner = options.get(winnerIndex);
        long payoutPerShare = getPayoutPerWinningShareCents();
        User marketMaker = users.require(marketMakerKey);
        MoneyPreview preview = new MoneyPreview(this);
        preview.observe(marketMaker);

        List<PlannedPayout> payouts = new ArrayList<>();
        long grossPayout = 0L;
        long totalCommission = 0L;
        for (EventParticipation participation : participations.values()) {
            long winningShares = participation.getHolding(winnerIndex).getShares();
            if (winningShares <= 0L) {
                continue;
            }
            User holder = users.require(participation.getUserKey());
            preview.observe(holder);
            long gross = Cents.times(payoutPerShare, winningShares);
            long commission = commissionType == CommissionType.ON_CLOSE
                    ? Cents.percentOf(gross, commissionPercent)
                    : 0L;
            long net = Cents.minus(gross, commission);
            preview.eventWithdraw(gross);
            preview.credit(holder.getKey(), net);
            preview.received(holder.getKey(), net);
            if (commission > 0L) {
                preview.addHoldingCommission(holder.getKey(), winnerIndex, commission);
                preview.credit(marketMaker.getKey(), commission);
                preview.received(marketMaker.getKey(), commission);
                preview.noteCommission(commission);
            }
            grossPayout = Cents.plus(grossPayout, gross);
            totalCommission = Cents.plus(totalCommission, commission);
            payouts.add(new PlannedPayout(holder.getKey(), holder.getName(), winningShares, gross,
                    commission, net));
        }

        long leftover = preview.eventBalance();
        if (leftover < 0L) {
            throw new IllegalStateException("event " + id + " paid out more than it held, which should be"
                    + " impossible; the account stands at " + leftover + " cents");
        }
        if (leftover > 0L) {
            preview.eventWithdraw(leftover);
            preview.credit(marketMaker.getKey(), leftover);
            preview.received(marketMaker.getKey(), leftover);
        }
        return new ClosePlan(winnerIndex, winner, payouts, grossPayout, totalCommission, leftover);
    }

    private CloseOutcome applyClose(ClosePlan plan, UserRegistry users) {
        EventOption winner = plan.winner;
        long payoutPerShare = getPayoutPerWinningShareCents();
        User marketMaker = users.require(marketMakerKey);
        EventParticipation marketMakerParticipation = participationFor(marketMaker);
        List<SettlementLine> lines = new ArrayList<>();

        for (PlannedPayout payout : plan.payouts) {
            User holder = users.require(payout.userKey);
            EventParticipation participation = participationFor(holder);
            account.withdraw(payout.gross);
            holder.credit(payout.net, "Payout for " + payout.winningShares + " winning share(s) of \""
                    + winner.getName() + "\" in event " + id);
            participation.received(payout.net);
            if (payout.commission > 0L) {
                participation.addCommission(plan.winnerIndex, payout.commission);
            }
            participation.record(TradeKind.SETTLEMENT, winner.getName(), plan.winnerIndex, false,
                    payout.winningShares, payout.net, payout.commission, payoutPerShare, null);
            recordHistory(TradeKind.SETTLEMENT, winner.getName(), plan.winnerIndex, false,
                    payout.winningShares, payout.net, payout.commission, payoutPerShare, null);
            if (payout.commission > 0L) {
                marketMaker.credit(payout.commission, "On-close commission from \"" + holder.getName()
                        + "\" in event " + id);
                marketMakerParticipation.received(payout.commission);
                account.noteCommission(payout.commission);
            }
            lines.add(new SettlementLine(payout.userName, payout.winningShares, payout.gross,
                    payout.commission, payout.net));
        }

        if (plan.leftover > 0L) {
            account.withdraw(plan.leftover);
            marketMaker.credit(plan.leftover, "Unspent balance of event " + id + " returned to its market maker");
            marketMakerParticipation.received(plan.leftover);
        }

        int cancelledOrders = cancelAllRestingOrders().size();
        for (EventParticipation participation : participations.values()) {
            participation.settleHoldings();
        }

        winningOptionIndex = plan.winnerIndex;
        status = EventStatus.CLOSED;

        return new CloseOutcome(id, name, winner.getName(), winner.getSharesBought(), plan.grossPayout,
                plan.totalCommission, plan.leftover, cancelledOrders, lines);
    }

    private static final class ClosePlan {
        private final int winnerIndex;
        private final EventOption winner;
        private final List<PlannedPayout> payouts;
        private final long grossPayout;
        private final long totalCommission;
        private final long leftover;

        private ClosePlan(int winnerIndex,
                          EventOption winner,
                          List<PlannedPayout> payouts,
                          long grossPayout,
                          long totalCommission,
                          long leftover) {
            this.winnerIndex = winnerIndex;
            this.winner = winner;
            this.payouts = payouts;
            this.grossPayout = grossPayout;
            this.totalCommission = totalCommission;
            this.leftover = leftover;
        }
    }

    private static final class PlannedPayout {
        private final String userKey;
        private final String userName;
        private final long winningShares;
        private final long gross;
        private final long commission;
        private final long net;

        private PlannedPayout(String userKey,
                              String userName,
                              long winningShares,
                              long gross,
                              long commission,
                              long net) {
            this.userKey = userKey;
            this.userName = userName;
            this.winningShares = winningShares;
            this.gross = gross;
            this.commission = commission;
            this.net = net;
        }
    }

    /* ------------------------------------------------------------------ shared helpers */

    /**
     * The participation record for this user, created if this is his first action here.
     */
    EventParticipation participationFor(User user) {
        return participations.computeIfAbsent(user.getKey(),
                key -> new EventParticipation(user.getName(), options.size()));
    }

    EventParticipation existingParticipation(String userKey) {
        return participations.get(userKey);
    }

    TradeRecord recordHistory(TradeKind kind,
                              String optionName,
                              int optionIndex,
                              boolean buy,
                              long quantity,
                              long amountCents,
                              long commissionCents,
                              Long pricePerShareCents,
                              String counterpartyName) {
        TradeRecord record = new TradeRecord(history.size() + 1, kind, optionName, optionIndex, buy,
                quantity, amountCents, commissionCents, pricePerShareCents, counterpartyName);
        history.add(record);
        return record;
    }

    /**
     * Takes the on-purchase commission from a buyer and pays it to the market maker.
     *
     * @return the commission charged, which is zero on an on-close event
     */
    long chargePurchaseCommission(User buyer,
                                  EventParticipation buyerParticipation,
                                  long baseAmountCents,
                                  UserRegistry users,
                                  String what) {
        if (commissionType != CommissionType.ON_PURCHASE) {
            return 0L;
        }
        long commission = Cents.percentOf(baseAmountCents, commissionPercent);
        if (commission == 0L) {
            return 0L;
        }

        buyer.debit(commission, "On-purchase commission on " + what + " in event " + id);
        buyerParticipation.paid(commission);

        User marketMaker = users.require(marketMakerKey);
        marketMaker.credit(commission, "On-purchase commission from \"" + buyer.getName() + "\" in event " + id);
        participationFor(marketMaker).received(commission);
        account.noteCommission(commission);
        return commission;
    }

    void addSharesToOption(int optionIndex, long quantity) {
        options.get(optionIndex).addShares(quantity);
    }

    void setMarketMaker(String marketMakerName) {
        this.marketMakerName = Names.display(marketMakerName);
        this.marketMakerKey = Names.key(marketMakerName);
    }

    void requireTradeable() {
        if (status != EventStatus.ACTIVE) {
            throw new EventNotTradeableException(id, name, status);
        }
    }

    void requireNotBlocked(User user) {
        if (user.isBlocked()) {
            throw new UserBlockedException(user.getName(), user.getCashCents());
        }
    }

    private void requireMarketMaker(User actor, String action) {
        if (!actor.getKey().equals(marketMakerKey)) {
            throw new NotMarketMakerException(actor.getName(), id, name, marketMakerName, action);
        }
    }

    /** Turns the 1-based option number a caller supplies into an index. */
    public int toOptionIndex(int optionNumber) {
        if (optionNumber < 1 || optionNumber > options.size()) {
            throw new InvalidSelectionException("option", optionNumber, options.size());
        }
        return optionNumber - 1;
    }

    public String getOptionName(int optionIndex) {
        return options.get(optionIndex).getName();
    }
}
