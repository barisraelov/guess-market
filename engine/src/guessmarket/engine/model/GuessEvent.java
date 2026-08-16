package guessmarket.engine.model;

import guessmarket.engine.exception.EventClosedException;
import guessmarket.engine.exception.InvalidQuantityException;
import guessmarket.engine.exception.InvalidSelectionException;
import guessmarket.engine.pricing.PricingEngine;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A single tradeable event. It owns its options, its money and its history, and it is the
 * only place where any of them are allowed to change.
 */
public class GuessEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Every share of the winning option is redeemed for one dollar. */
    public static final double PAYOUT_PER_WINNING_SHARE = 1.0;

    private final int id;
    private final String name;
    private final String description;
    private final int commissionPercent;
    private final CommissionType commissionType;
    private final List<EventOption> options;
    private final PricingEngine pricingEngine;
    private final EventAccount account;
    private final List<TradeRecord> trades;

    private EventStatus status;
    private int winningOptionIndex;

    public GuessEvent(int id,
                      String name,
                      String description,
                      int commissionPercent,
                      CommissionType commissionType,
                      List<String> optionNames,
                      PricingEngine pricingEngine) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.commissionPercent = commissionPercent;
        this.commissionType = commissionType;
        this.pricingEngine = pricingEngine;
        this.options = new ArrayList<>();
        for (String optionName : optionNames) {
            this.options.add(new EventOption(optionName));
        }
        this.trades = new ArrayList<>();
        this.status = EventStatus.ACTIVE;
        this.winningOptionIndex = -1;
        this.account = new EventAccount(pricingEngine.initialSubsidy());
    }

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

    public EventAccount getAccount() {
        return account;
    }

    public EventStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return status == EventStatus.ACTIVE;
    }

    /** The winning option, or {@code null} while the event is still active. */
    public EventOption getWinningOption() {
        return winningOptionIndex < 0 ? null : options.get(winningOptionIndex);
    }

    /** The trade history, most recent trade first. */
    public List<TradeRecord> getTradesLatestFirst() {
        List<TradeRecord> reversed = new ArrayList<>(trades);
        Collections.reverse(reversed);
        return Collections.unmodifiableList(reversed);
    }

    public double[] getOptionValues() {
        return pricingEngine.optionValues(currentQuantities());
    }

    /**
     * Buys shares of one option on behalf of the single participant of this exercise.
     *
     * @param optionNumber the 1-based option the user picked
     * @param quantity     how many shares to buy
     */
    public PurchaseOutcome buy(int optionNumber, long quantity) {
        requireActive();
        int optionIndex = toOptionIndex(optionNumber);
        if (quantity <= 0) {
            throw new InvalidQuantityException(quantity, "the amount of shares must be a positive whole number");
        }

        double sharesCost = pricingEngine.costOfPurchase(currentQuantities(), optionIndex, quantity);
        double commission = commissionType == CommissionType.ON_PURCHASE
                ? sharesCost * commissionPercent / 100.0
                : 0.0;

        EventOption option = options.get(optionIndex);
        option.addShares(quantity);
        account.depositTradePayment(sharesCost);
        if (commission > 0.0) {
            account.depositCommission(commission);
        }
        trades.add(new TradeRecord(trades.size() + 1, option.getName(), quantity, sharesCost, commission));

        return new PurchaseOutcome(option.getName(), quantity, sharesCost, commission);
    }

    /**
     * Decides the event in favour of one option and settles it: the closing commission is
     * taken where relevant and the winners are paid out of the event account.
     *
     * @param optionNumber the 1-based winning option
     */
    public CloseOutcome close(int optionNumber) {
        requireActive();
        int optionIndex = toOptionIndex(optionNumber);
        EventOption winner = options.get(optionIndex);

        double grossPayout = winner.getSharesBought() * PAYOUT_PER_WINNING_SHARE;
        double closingCommission = commissionType == CommissionType.ON_CLOSE
                ? grossPayout * commissionPercent / 100.0
                : 0.0;

        // The full value of the winning shares leaves the account and the closing
        // commission comes straight back into it, so the winners keep the difference.
        account.withdrawPayout(grossPayout);
        if (closingCommission > 0.0) {
            account.depositCommission(closingCommission);
        }

        winningOptionIndex = optionIndex;
        status = EventStatus.CLOSED;

        return new CloseOutcome(winner.getName(), winner.getSharesBought(), grossPayout, closingCommission);
    }

    private void requireActive() {
        if (!isActive()) {
            throw new EventClosedException(id, name, getWinningOption().getName());
        }
    }

    private int toOptionIndex(int optionNumber) {
        if (optionNumber < 1 || optionNumber > options.size()) {
            throw new InvalidSelectionException("option", optionNumber, options.size());
        }
        return optionNumber - 1;
    }

    private long[] currentQuantities() {
        long[] quantities = new long[options.size()];
        for (int i = 0; i < options.size(); i++) {
            quantities[i] = options.get(i).getSharesBought();
        }
        return quantities;
    }
}
