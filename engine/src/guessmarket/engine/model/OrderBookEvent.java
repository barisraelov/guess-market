package guessmarket.engine.model;

import guessmarket.engine.exception.InsufficientSharesException;
import guessmarket.engine.exception.InvalidQuantityException;
import guessmarket.engine.exception.InvalidSideException;
import guessmarket.engine.exception.OrderNotFoundException;
import guessmarket.engine.exception.PriceOutOfRangeException;
import guessmarket.engine.matching.MatchingEngine;
import guessmarket.engine.matching.MatchPlan;
import guessmarket.engine.matching.PlannedFill;
import guessmarket.engine.matching.PlannedMint;
import guessmarket.engine.money.Cents;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

/**
 * An event traded on a central limit order book.
 *
 * <p>Shares exist only in pairs. The market maker's opening investment buys as many pairs
 * as fit into the base value, and later pairs can be minted between two buyers on opposite
 * options when minting is allowed. Resales move existing shares from one holder to another
 * and never touch the event account.</p>
 *
 * <p>Cash is not reserved when an order is placed. Shares offered for sale <em>are</em>
 * locked, because otherwise the same holding could be sold twice and the event would be
 * unable to pay the winners.</p>
 */
public class OrderBookEvent extends GuessEvent {

    @Serial
    private static final long serialVersionUID = 1L;

    private final int initialWholeUnits;
    private final int baseValueWholeUnits;
    private final boolean mintingAllowed;
    private final OrderBook[] books;

    private long nextOrderId;
    private long nextSequenceNumber;

    public OrderBookEvent(int id,
                          String name,
                          String description,
                          int commissionPercent,
                          CommissionType commissionType,
                          List<String> optionNames,
                          int initialWholeUnits,
                          int baseValueWholeUnits,
                          boolean mintingAllowed) {
        super(id, name, description, commissionPercent, commissionType, optionNames);
        this.initialWholeUnits = initialWholeUnits;
        this.baseValueWholeUnits = baseValueWholeUnits;
        this.mintingAllowed = mintingAllowed;
        this.books = new OrderBook[optionNames.size()];
        for (int i = 0; i < books.length; i++) {
            this.books[i] = new OrderBook(i);
        }
        this.nextOrderId = 1L;
        this.nextSequenceNumber = 1L;
    }

    @Override
    public EventKind getKind() {
        return EventKind.ORDER_BOOK;
    }

    @Override
    public long getPayoutPerWinningShareCents() {
        return Cents.fromWholeUnits(baseValueWholeUnits);
    }

    @Override
    public long getOpeningCostCents() {
        return Cents.fromWholeUnits(initialWholeUnits);
    }

    public int getInitialWholeUnits() {
        return initialWholeUnits;
    }

    public int getBaseValueWholeUnits() {
        return baseValueWholeUnits;
    }

    public boolean isMintingAllowed() {
        return mintingAllowed;
    }

    public OrderBook getBook(int optionIndex) {
        return books[optionIndex];
    }

    public OrderBook[] getBooks() {
        return books;
    }

    /**
     * A price that can be used to value a holding of this option: last traded if anything
     * has traded, otherwise the mid if both sides of the book are present, otherwise
     * {@code null} so the screens can show N/A rather than a made-up zero.
     */
    public Long referencePriceCents(int optionIndex) {
        BookStatistics stats = books[optionIndex].getStatistics();
        if (stats.getLastTradedPriceCents() != null) {
            return stats.getLastTradedPriceCents();
        }
        return stats.getMidPriceCents();
    }

    @Override
    OpenOutcome fund(User marketMaker, EventParticipation marketMakerParticipation) {
        long cost = getOpeningCostCents();
        long pairs = baseValueWholeUnits == 0 ? 0L : (long) initialWholeUnits / (long) baseValueWholeUnits;
        long remainderCents = Cents.fromWholeUnits(initialWholeUnits % baseValueWholeUnits);

        marketMaker.debit(cost, "Opening investment in order-book event " + getId());
        marketMakerParticipation.paid(cost);
        getAccount().fund(cost);

        if (pairs > 0L) {
            long pairCostCents = getPayoutPerWinningShareCents();
            long yesPaid = Cents.times(pairCostCents / 2L, pairs);
            long noPaid = Cents.minus(Cents.times(pairCostCents, pairs), yesPaid);

            addSharesToOption(0, pairs);
            addSharesToOption(1, pairs);
            marketMakerParticipation.addBought(0, pairs, yesPaid, 0L);
            marketMakerParticipation.addBought(1, pairs, noPaid, 0L);
            marketMakerParticipation.record(TradeKind.INITIAL_MINT, getOptionName(0), 0, true,
                    pairs, yesPaid, 0L, null, null);
            marketMakerParticipation.record(TradeKind.INITIAL_MINT, getOptionName(1), 1, true,
                    pairs, noPaid, 0L, null, null);
            recordHistory(TradeKind.INITIAL_MINT, getOptionName(0), 0, true, pairs, yesPaid, 0L, null, null);
            recordHistory(TradeKind.INITIAL_MINT, getOptionName(1), 1, true, pairs, noPaid, 0L, null, null);
        }

        return new OpenOutcome(getId(), getName(), cost, pairs, remainderCents);
    }

    /**
     * Submits an order: match against the same option, then try to mint, then rest whatever
     * is left. The matching engine only produces a plan; this method is what applies it.
     */
    public OrderPlacementOutcome placeOrder(User actor,
                                            int optionNumber,
                                            Side side,
                                            long quantity,
                                            long priceCents,
                                            UserRegistry users) {
        requireTradeable();
        requireNotBlocked(actor);
        int optionIndex = toOptionIndex(optionNumber);
        requireSaneQuantity(quantity);
        requireSanePrice(priceCents);
        requireSaneSide(side);

        EventParticipation participation = participationFor(actor);
        if (side == Side.SELL) {
            long held = participation.getHolding(optionIndex).getShares();
            long locked = books[optionIndex].getSharesLockedForSaleBy(actor.getKey());
            if (quantity > held - locked) {
                throw new InsufficientSharesException(actor.getName(), getOptionName(optionIndex),
                        quantity, held, locked);
            }
        }

        Order incoming = new Order(nextOrderId++, nextSequenceNumber++, actor.getName(), side,
                optionIndex, quantity, priceCents);
        OrderBook ownBook = books[optionIndex];
        OrderBook oppositeBook = books[1 - optionIndex];

        MatchPlan plan = MatchingEngine.plan(ownBook, oppositeBook, incoming,
                getPayoutPerWinningShareCents(), mintingAllowed);

        List<ExecutionLine> executions = new ArrayList<>();
        for (PlannedFill fill : plan.getFills()) {
            executions.add(applyFill(incoming, fill, users));
        }
        for (PlannedMint mint : plan.getMints()) {
            executions.add(applyMint(incoming, mint, users));
        }

        long resting = plan.getQuantityToRest();
        if (resting > 0L) {
            ownBook.rest(incoming);
        }

        return new OrderPlacementOutcome(incoming.getId(), getId(), getOptionName(optionIndex), side,
                quantity, incoming.getFilledQuantity(), incoming.getRemainingQuantity(), executions);
    }

    public Order cancelOrder(User actor, long orderId) {
        requireNotBlocked(actor);
        for (OrderBook book : books) {
            Order resting = book.findRestingOrder(orderId);
            if (resting == null) {
                continue;
            }
            if (!resting.getUserKey().equals(actor.getKey())) {
                throw new OrderNotFoundException(orderId, getId(),
                        "it belongs to \"" + resting.getUserName() + "\", not to \"" + actor.getName() + "\"");
            }
            book.remove(resting);
            return resting;
        }
        throw new OrderNotFoundException(orderId, getId(), "it is not resting in either book");
    }

    @Override
    List<Order> cancelAllRestingOrders() {
        List<Order> cancelled = new ArrayList<>();
        for (OrderBook book : books) {
            cancelled.addAll(book.cancelEverything());
        }
        return cancelled;
    }

    @Override
    List<Order> cancelRestingOrdersOf(String userKey) {
        List<Order> cancelled = new ArrayList<>();
        for (OrderBook book : books) {
            cancelled.addAll(book.cancelAllBy(userKey));
        }
        return cancelled;
    }

    private ExecutionLine applyFill(Order incoming, PlannedFill fill, UserRegistry users) {
        Order resting = fill.getRestingOrder();
        long quantity = fill.getQuantity();
        long priceCents = fill.getExecutionPriceCents();
        long amount = Cents.times(priceCents, quantity);
        int optionIndex = incoming.getOptionIndex();
        String optionName = getOptionName(optionIndex);

        User incomingUser = users.require(incoming.getUserKey());
        User restingUser = users.require(resting.getUserKey());
        EventParticipation incomingPart = participationFor(incomingUser);
        EventParticipation restingPart = participationFor(restingUser);

        User buyer = fill.isIncomingBuyer() ? incomingUser : restingUser;
        User seller = fill.isIncomingBuyer() ? restingUser : incomingUser;
        EventParticipation buyerPart = fill.isIncomingBuyer() ? incomingPart : restingPart;
        EventParticipation sellerPart = fill.isIncomingBuyer() ? restingPart : incomingPart;

        buyer.debit(amount, "Bought " + quantity + " share(s) of \"" + optionName + "\" in event " + getId()
                + " from \"" + seller.getName() + "\"");
        buyerPart.paid(amount);
        seller.credit(amount, "Sold " + quantity + " share(s) of \"" + optionName + "\" in event " + getId()
                + " to \"" + buyer.getName() + "\"");
        sellerPart.received(amount);

        long commission = chargePurchaseCommission(buyer, buyerPart, amount, users,
                quantity + " share(s) of \"" + optionName + "\"");

        sellerPart.removeSold(optionIndex, quantity);
        buyerPart.addBought(optionIndex, quantity, amount, commission);

        buyerPart.record(TradeKind.RESALE, optionName, optionIndex, true, quantity, amount, commission,
                priceCents, seller.getName());
        sellerPart.record(TradeKind.RESALE, optionName, optionIndex, false, quantity, amount, 0L,
                priceCents, buyer.getName());
        recordHistory(TradeKind.RESALE, optionName, optionIndex, true, quantity, amount, commission,
                priceCents, seller.getName());

        incoming.reduceBy(quantity);
        resting.reduceBy(quantity);
        books[optionIndex].noteTradedPrice(priceCents);
        books[optionIndex].removeFullyFilled();

        boolean incomingAcquired = fill.isIncomingBuyer();
        return new ExecutionLine(TradeKind.RESALE, optionName, incomingAcquired, quantity, priceCents,
                amount, incomingAcquired ? commission : 0L,
                incomingAcquired ? seller.getName() : buyer.getName());
    }

    private ExecutionLine applyMint(Order incoming, PlannedMint mint, UserRegistry users) {
        Order resting = mint.getRestingOrder();
        long quantity = mint.getQuantity();
        long incomingPrice = mint.getIncomingPriceCents();
        long restingPrice = mint.getRestingPriceCents();
        long incomingAmount = Cents.times(incomingPrice, quantity);
        long restingAmount = Cents.times(restingPrice, quantity);

        int incomingOption = incoming.getOptionIndex();
        int restingOption = resting.getOptionIndex();
        String incomingName = getOptionName(incomingOption);
        String restingName = getOptionName(restingOption);

        User incomingUser = users.require(incoming.getUserKey());
        User restingUser = users.require(resting.getUserKey());
        EventParticipation incomingPart = participationFor(incomingUser);
        EventParticipation restingPart = participationFor(restingUser);

        incomingUser.debit(incomingAmount, "Minted " + quantity + " share(s) of \"" + incomingName
                + "\" in event " + getId());
        incomingPart.paid(incomingAmount);
        getAccount().deposit(incomingAmount);

        restingUser.debit(restingAmount, "Minted " + quantity + " share(s) of \"" + restingName
                + "\" in event " + getId());
        restingPart.paid(restingAmount);
        getAccount().deposit(restingAmount);

        long incomingCommission = chargePurchaseCommission(incomingUser, incomingPart, incomingAmount, users,
                quantity + " minted share(s) of \"" + incomingName + "\"");
        long restingCommission = chargePurchaseCommission(restingUser, restingPart, restingAmount, users,
                quantity + " minted share(s) of \"" + restingName + "\"");

        incomingPart.addBought(incomingOption, quantity, incomingAmount, incomingCommission);
        restingPart.addBought(restingOption, quantity, restingAmount, restingCommission);
        addSharesToOption(incomingOption, quantity);
        addSharesToOption(restingOption, quantity);

        incomingPart.record(TradeKind.PEER_MINT, incomingName, incomingOption, true, quantity,
                incomingAmount, incomingCommission, incomingPrice, restingUser.getName());
        restingPart.record(TradeKind.PEER_MINT, restingName, restingOption, true, quantity,
                restingAmount, restingCommission, restingPrice, incomingUser.getName());
        recordHistory(TradeKind.PEER_MINT, incomingName, incomingOption, true, quantity,
                incomingAmount, incomingCommission, incomingPrice, restingUser.getName());
        recordHistory(TradeKind.PEER_MINT, restingName, restingOption, true, quantity,
                restingAmount, restingCommission, restingPrice, incomingUser.getName());

        incoming.reduceBy(quantity);
        resting.reduceBy(quantity);
        books[incomingOption].noteTradedPrice(incomingPrice);
        books[restingOption].noteTradedPrice(restingPrice);
        books[restingOption].removeFullyFilled();

        return new ExecutionLine(TradeKind.PEER_MINT, incomingName, true, quantity, incomingPrice,
                incomingAmount, incomingCommission, restingUser.getName());
    }

    private void requireSaneSide(Side side) {
        if (side == null) {
            throw new InvalidSideException();
        }
    }

    private void requireSaneQuantity(long quantity) {
        if (quantity <= 0L) {
            throw new InvalidQuantityException(quantity, "the amount of shares must be a positive whole number");
        }
        if (quantity > MAX_ORDER_QUANTITY) {
            throw new InvalidQuantityException(quantity,
                    "the amount of shares must not exceed " + MAX_ORDER_QUANTITY);
        }
    }

    private void requireSanePrice(long priceCents) {
        long max = getPayoutPerWinningShareCents() - 1L;
        if (priceCents < 1L || priceCents > max) {
            throw new PriceOutOfRangeException(priceCents, getPayoutPerWinningShareCents());
        }
    }
}
