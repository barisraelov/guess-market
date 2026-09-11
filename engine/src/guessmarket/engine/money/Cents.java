package guessmarket.engine.money;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Every amount of money in the system is a whole number of cents held in a {@code long}.
 *
 * <p>Order book prices are quoted in cents to begin with, so keeping money in cents makes
 * the entire matching engine exact: no accumulated floating point drift, and a total that
 * can be compared for equality rather than "close enough". The only place a {@code double}
 * still appears is the LMSR cost function, which is genuinely a real-valued formula; its
 * result is converted here, once, at the moment it is charged.</p>
 *
 * <p>Rounding is always HALF_UP and is always applied to the individual fill rather than
 * to a running total, because that is how the lecturer's simulator charges commission -
 * trade by trade.</p>
 */
public final class Cents {

    /** Cents in one whole currency unit. */
    public static final long PER_UNIT = 100L;

    private Cents() {
    }

    /** Converts a whole-unit amount as it appears in the XML file into cents. */
    public static long fromWholeUnits(long wholeUnits) {
        return Math.multiplyExact(wholeUnits, PER_UNIT);
    }

    /**
     * Converts a real-valued amount of currency into cents, rounding HALF_UP.
     *
     * <p>Used only where the source of the number really is a real-valued formula, which
     * in this system means the LMSR cost function.</p>
     */
    public static long fromAmount(double amount) {
        return BigDecimal.valueOf(amount)
                .movePointRight(2)
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();
    }

    /** Converts cents back to a real-valued amount, for the LMSR formulae only. */
    public static double toAmount(long cents) {
        return cents / (double) PER_UNIT;
    }

    /** {@code quantity} shares at {@code priceCents} each, refusing to overflow silently. */
    public static long times(long priceCents, long quantity) {
        return Math.multiplyExact(priceCents, quantity);
    }

    public static long plus(long a, long b) {
        return Math.addExact(a, b);
    }

    public static long minus(long a, long b) {
        return Math.subtractExact(a, b);
    }

    /**
     * A whole percentage of an amount, rounded HALF_UP.
     *
     * <p>This is the single rounding rule for commission in the whole engine.</p>
     *
     * @throws IllegalArgumentException for a negative amount or percentage
     */
    public static long percentOf(long amountCents, int percent) {
        if (amountCents < 0) {
            throw new IllegalArgumentException("commission cannot be taken from a negative amount: " + amountCents);
        }
        if (percent < 0) {
            throw new IllegalArgumentException("a negative commission percentage makes no sense: " + percent);
        }
        return divideHalfUp(Math.multiplyExact(amountCents, percent), 100L);
    }

    /**
     * {@code numerator / denominator} rounded HALF_UP, for non-negative operands.
     *
     * <p>Written as {@code (2n + d) / 2d} so that the half-way case is decided by integer
     * arithmetic instead of by a floating point comparison.</p>
     */
    public static long divideHalfUp(long numerator, long denominator) {
        if (numerator < 0 || denominator <= 0) {
            throw new IllegalArgumentException(
                    "divideHalfUp expects a non-negative numerator and a positive denominator, got "
                            + numerator + " / " + denominator);
        }
        long doubled = Math.addExact(Math.multiplyExact(2L, numerator), denominator);
        return doubled / Math.multiplyExact(2L, denominator);
    }

    /** The mid point between two prices, rounded HALF_UP. */
    public static long midPoint(long lowCents, long highCents) {
        return divideHalfUp(Math.addExact(lowCents, highCents), 2L);
    }
}
