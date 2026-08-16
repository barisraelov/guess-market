package guessmarket.engine.pricing;

import java.io.Serializable;

/**
 * Prices an event: it decides what each outcome is currently worth and what a given
 * purchase costs.
 *
 * <p>Only the LMSR rule is offered in this exercise, but every caller works through this
 * abstraction so that adding a second trading mechanism later does not ripple outwards.</p>
 */
public interface PricingEngine extends Serializable {

    /**
     * The money that has to be placed in the event account before any trading can happen.
     */
    double initialSubsidy();

    /**
     * The price of buying {@code quantity} shares of one option, given the shares the
     * market already absorbed. Commission is not part of this figure.
     *
     * @param currentQuantities shares bought so far, indexed by option
     * @param optionIndex       the 0-based option being bought
     */
    double costOfPurchase(long[] currentQuantities, int optionIndex, long quantity);

    /**
     * The current value of every option, each in the range 0..1 and together summing to 1.
     */
    double[] optionValues(long[] currentQuantities);
}
