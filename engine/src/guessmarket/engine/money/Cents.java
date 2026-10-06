package guessmarket.engine.money;

import guessmarket.engine.exception.ArithmeticOverflowException;

import java.math.BigDecimal;
import java.math.BigInteger;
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
        return exact(() -> Math.multiplyExact(wholeUnits, PER_UNIT),
                "Converting " + wholeUnits + " whole units to cents does not fit in a 64-bit integer.");
    }

    /**
     * Converts a real-valued amount of currency into cents, rounding HALF_UP.
     *
     * <p>Used only where the source of the number really is a real-valued formula, which
     * in this system means the LMSR cost function.</p>
     */
    public static long fromAmount(double amount) {
        try {
            return BigDecimal.valueOf(amount)
                    .movePointRight(2)
                    .setScale(0, RoundingMode.HALF_UP)
                    .longValueExact();
        } catch (ArithmeticException ex) {
            throw new ArithmeticOverflowException(
                    "Converting the computed amount to cents does not fit in a 64-bit integer.", ex);
        }
    }

    /** Converts cents back to a real-valued amount, for the LMSR formulae only. */
    public static double toAmount(long cents) {
        return cents / (double) PER_UNIT;
    }

    /** {@code quantity} shares at {@code priceCents} each, refusing to overflow silently. */
    public static long times(long priceCents, long quantity) {
        return exact(() -> Math.multiplyExact(priceCents, quantity),
                "Multiplying " + priceCents + " cents by quantity " + quantity
                        + " does not fit in a 64-bit integer.");
    }

    public static long plus(long a, long b) {
        return exact(() -> Math.addExact(a, b),
                "Adding " + a + " and " + b + " does not fit in a 64-bit integer.");
    }

    public static long minus(long a, long b) {
        return exact(() -> Math.subtractExact(a, b),
                "Subtracting " + b + " from " + a + " does not fit in a 64-bit integer.");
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
        BigInteger product = BigInteger.valueOf(amountCents).multiply(BigInteger.valueOf(percent));
        return divideHalfUpExact(product, BigInteger.valueOf(100L),
                "Commission of " + percent + "% on " + amountCents
                        + " cents does not fit in a 64-bit integer.");
    }

    /**
     * {@code numerator / denominator} rounded HALF_UP, for non-negative operands.
     *
     * <p>The half-way case is decided by comparing {@code 2 * remainder} with the
     * denominator in exact integer arithmetic. Intermediate products that do not fit in a
     * {@code long} are allowed; only a final quotient that does not fit is rejected.</p>
     */
    public static long divideHalfUp(long numerator, long denominator) {
        if (numerator < 0 || denominator <= 0) {
            throw new IllegalArgumentException(
                    "divideHalfUp expects a non-negative numerator and a positive denominator, got "
                            + numerator + " / " + denominator);
        }
        return divideHalfUpExact(BigInteger.valueOf(numerator), BigInteger.valueOf(denominator),
                "Rounding " + numerator + " / " + denominator + " does not fit in a 64-bit integer.");
    }

    private static long divideHalfUpExact(BigInteger numerator, BigInteger denominator, String message) {
        BigInteger[] parts = numerator.divideAndRemainder(denominator);
        BigInteger quotient = parts[0];
        BigInteger remainder = parts[1];
        if (remainder.shiftLeft(1).compareTo(denominator) >= 0) {
            quotient = quotient.add(BigInteger.ONE);
        }
        try {
            return quotient.longValueExact();
        } catch (ArithmeticException ex) {
            throw new ArithmeticOverflowException(message, ex);
        }
    }

    /** The mid point between two prices, rounded HALF_UP. */
    public static long midPoint(long lowCents, long highCents) {
        return divideHalfUp(plus(lowCents, highCents), 2L);
    }

    private static long exact(ExactLong operation, String message) {
        try {
            return operation.getAsLong();
        } catch (ArithmeticException ex) {
            throw new ArithmeticOverflowException(message, ex);
        }
    }

    @FunctionalInterface
    private interface ExactLong {
        long getAsLong();
    }
}
