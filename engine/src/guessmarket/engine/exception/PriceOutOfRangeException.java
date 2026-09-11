package guessmarket.engine.exception;

/**
 * Raised when an order is priced outside the range a share can possibly be worth.
 *
 * <p>A share pays out the base value if its option wins and nothing if it loses, so no
 * rational price sits at or beyond either end of that range. The lecturer's simulator says
 * the same thing in the same words when it turns an order away: "Price must be between
 * $0.01 and $0.99 - a YES share can never be worth more than the $1 it pays out."</p>
 */
public class PriceOutOfRangeException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public PriceOutOfRangeException(long priceCents, long baseValueCents) {
        super("A price of " + priceCents + " cents is not allowed: it must be between 1 and "
                + (baseValueCents - 1) + " cents, because a share can never be worth more than the "
                + baseValueCents + " cents it pays out, nor nothing at all.");
    }
}
