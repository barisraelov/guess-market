package guessmarket.engine.model;

import java.io.Serializable;

/**
 * The money held by a single event (its "contract" account).
 *
 * <p>The account opens holding the subsidy the market maker injected in order to run the
 * event. Purchases and commissions flow in, and the winners' payout flows out when the
 * event is decided. Per the clarification published for this exercise the account is
 * deliberately <em>not</em> emptied on close: whatever is left over is exactly what the
 * market maker gets back, which is why {@link #getMarketMakerNetResult()} is meaningful
 * both during and after the event.</p>
 */
public class EventAccount implements Serializable {

    private static final long serialVersionUID = 1L;

    private final double initialSubsidy;
    private double balance;
    private double totalCommissionCollected;

    public EventAccount(double initialSubsidy) {
        this.initialSubsidy = initialSubsidy;
        this.balance = initialSubsidy;
        this.totalCommissionCollected = 0.0;
    }

    public double getInitialSubsidy() {
        return initialSubsidy;
    }

    public double getBalance() {
        return balance;
    }

    public double getTotalCommissionCollected() {
        return totalCommissionCollected;
    }

    /**
     * How the event has treated the market maker so far: positive means the subsidy has
     * been more than recovered, negative means it is still out of pocket by that amount.
     */
    public double getMarketMakerNetResult() {
        return balance - initialSubsidy;
    }

    void depositTradePayment(double amount) {
        balance += amount;
    }

    void depositCommission(double amount) {
        balance += amount;
        totalCommissionCollected += amount;
    }

    void withdrawPayout(double amount) {
        balance -= amount;
    }
}
