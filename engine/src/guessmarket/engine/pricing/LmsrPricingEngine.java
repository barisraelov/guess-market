package guessmarket.engine.pricing;

/**
 * Hanson's Logarithmic Market Scoring Rule.
 *
 * <p>The whole rule rests on one cost function, which says how much money the market has
 * committed once the given share quantities have been bought:</p>
 *
 * <pre>{@code C(q) = b * ln( sum over i of e^(q_i / b) )}</pre>
 *
 * <p>Everything else follows from it. An option is worth the softmax of its own quantity,
 * a purchase costs the difference the cost function moves by, and the subsidy the market
 * maker has to put up front is simply the cost function at zero, {@code b * ln(2)} for a
 * two-outcome event.</p>
 */
public class LmsrPricingEngine implements PricingEngine {

    private static final long serialVersionUID = 1L;

    private final int liquidity;

    public LmsrPricingEngine(int liquidity) {
        this.liquidity = liquidity;
    }

    public int getLiquidity() {
        return liquidity;
    }

    @Override
    public double initialSubsidy() {
        return cost(new long[]{0L, 0L});
    }

    @Override
    public double costOfPurchase(long[] currentQuantities, int optionIndex, long quantity) {
        long[] after = currentQuantities.clone();
        after[optionIndex] += quantity;
        return cost(after) - cost(currentQuantities);
    }

    @Override
    public double[] optionValues(long[] currentQuantities) {
        double[] exponents = exponents(currentQuantities);
        double maxExponent = max(exponents);

        double sumOfShiftedWeights = 0.0;
        for (double exponent : exponents) {
            sumOfShiftedWeights += Math.exp(exponent - maxExponent);
        }

        double[] values = new double[exponents.length];
        for (int i = 0; i < exponents.length; i++) {
            values[i] = Math.exp(exponents[i] - maxExponent) / sumOfShiftedWeights;
        }
        return values;
    }

    /**
     * The LMSR cost function. It is evaluated in shifted form so that a large quantity
     * relative to the liquidity cannot overflow {@code Math.exp}.
     */
    private double cost(long[] quantities) {
        double[] exponents = exponents(quantities);
        double maxExponent = max(exponents);

        double sumOfShiftedWeights = 0.0;
        for (double exponent : exponents) {
            sumOfShiftedWeights += Math.exp(exponent - maxExponent);
        }
        return liquidity * (maxExponent + Math.log(sumOfShiftedWeights));
    }

    private double[] exponents(long[] quantities) {
        double[] exponents = new double[quantities.length];
        for (int i = 0; i < quantities.length; i++) {
            exponents[i] = (double) quantities[i] / liquidity;
        }
        return exponents;
    }

    private static double max(double[] values) {
        double maximum = values[0];
        for (double value : values) {
            if (value > maximum) {
                maximum = value;
            }
        }
        return maximum;
    }
}
