package guessmarket.engine.model;

import guessmarket.engine.exception.InvalidQuantityException;
import guessmarket.engine.money.Cents;
import guessmarket.engine.pricing.PricingEngine;

import java.io.Serial;
import java.util.Collections;
import java.util.List;

/**
 * An event traded against Hanson's logarithmic market scoring rule.
 *
 * <p>There is no counterparty here: the market itself always quotes a price, and the market
 * maker's opening subsidy is what pays for that guarantee. Because a buyer deals with the
 * curve rather than with another user, the two options are entirely independent - it is
 * perfectly normal for one to have far more shares outstanding than the other, and the
 * pairing invariant that governs an order book event does not apply.</p>
 */
public class LmsrEvent extends GuessEvent {

    @Serial
    private static final long serialVersionUID = 1L;

    /** A winning share redeems for one whole currency unit, as it did in the first exercise. */
    private static final long PAYOUT_PER_WINNING_SHARE_CENTS = Cents.PER_UNIT;

    private final PricingEngine pricingEngine;

    public LmsrEvent(int id,
                     String name,
                     String description,
                     int commissionPercent,
                     CommissionType commissionType,
                     List<String> optionNames,
                     PricingEngine pricingEngine) {
        super(id, name, description, commissionPercent, commissionType, optionNames);
        this.pricingEngine = pricingEngine;
    }

    @Override
    public EventKind getKind() {
        return EventKind.LMSR;
    }

    @Override
    public long getPayoutPerWinningShareCents() {
        return PAYOUT_PER_WINNING_SHARE_CENTS;
    }

    /** The subsidy the rule needs in order to be able to quote at all: {@code b * ln(2)}. */
    @Override
    public long getOpeningCostCents() {
        return Cents.fromAmount(pricingEngine.initialSubsidy());
    }

    public PricingEngine getPricingEngine() {
        return pricingEngine;
    }

    public int getLiquidity() {
        return pricingEngine instanceof guessmarket.engine.pricing.LmsrPricingEngine lmsr
                ? lmsr.getLiquidity()
                : 0;
    }

    /** The current value of each option, between 0 and 1. */
    public double[] getOptionValues() {
        return pricingEngine.optionValues(currentQuantities());
    }

    /** What buying this many shares of this option would cost right now, before commission. */
    public long quoteCostCents(int optionIndex, long quantity) {
        return Cents.fromAmount(pricingEngine.costOfPurchase(currentQuantities(), optionIndex, quantity));
    }

    @Override
    OpenOutcome fund(User marketMaker, EventParticipation marketMakerParticipation) {
        long subsidy = getOpeningCostCents();
        marketMaker.debit(subsidy, "Subsidy to open LMSR event " + getId());
        marketMakerParticipation.paid(subsidy);
        getAccount().fund(subsidy);
        return new OpenOutcome(getId(), getName(), subsidy, 0L, 0L);
    }

    /**
     * Buys shares of one option from the market.
     *
     * <p>The cost is the distance the cost curve moves, converted to cents once, at the
     * moment it is charged. The payment funds the event account; the commission, if the
     * event charges one on purchase, goes to the market maker.</p>
     */
    public PurchaseOutcome buy(User buyer, int optionNumber, long quantity, UserRegistry users) {
        requireTradeable();
        requireNotBlocked(buyer);
        int optionIndex = toOptionIndex(optionNumber);
        requireSaneQuantity(quantity);

        long cost = quoteCostCents(optionIndex, quantity);
        long commission = getCommissionType() == CommissionType.ON_PURCHASE
                ? Cents.percentOf(cost, getCommissionPercent())
                : 0L;
        User marketMaker = users.require(getMarketMakerKey());
        MoneyPreview preview = new MoneyPreview(this);
        preview.observe(buyer);
        preview.observe(marketMaker);
        preview.debit(buyer.getKey(), cost);
        preview.paid(buyer.getKey(), cost);
        preview.eventDeposit(cost);
        preview.addOptionShares(optionIndex, quantity);
        if (commission > 0L) {
            preview.debit(buyer.getKey(), commission);
            preview.paid(buyer.getKey(), commission);
            preview.credit(marketMaker.getKey(), commission);
            preview.received(marketMaker.getKey(), commission);
            preview.noteCommission(commission);
        }
        preview.addBought(buyer.getKey(), optionIndex, quantity, cost, commission);

        EventParticipation participation = participationFor(buyer);
        String optionName = getOptionName(optionIndex);

        buyer.debit(cost, "Bought " + quantity + " share(s) of \"" + optionName + "\" in event " + getId());
        participation.paid(cost);
        getAccount().deposit(cost);
        addSharesToOption(optionIndex, quantity);

        chargePurchaseCommission(buyer, participation, cost, users,
                quantity + " share(s) of \"" + optionName + "\"");

        participation.addBought(optionIndex, quantity, cost, commission);
        participation.record(TradeKind.LMSR_PURCHASE, optionName, optionIndex, true,
                quantity, cost, commission, null, null);
        recordHistory(TradeKind.LMSR_PURCHASE, optionName, optionIndex, true,
                quantity, cost, commission, null, null);

        return new PurchaseOutcome(getId(), optionName, optionIndex, quantity, cost, commission,
                buyer.getCashCents() < 0L);
    }

    @Override
    List<Order> cancelAllRestingOrders() {
        return Collections.emptyList();
    }

    @Override
    List<Order> cancelRestingOrdersOf(String userKey) {
        return Collections.emptyList();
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

    private long[] currentQuantities() {
        List<EventOption> options = getOptions();
        long[] quantities = new long[options.size()];
        for (int i = 0; i < options.size(); i++) {
            quantities[i] = options.get(i).getSharesBought();
        }
        return quantities;
    }
}
