package guessmarket.engine.exception;

/**
 * Raised when a user tries to offer for sale more shares than he can actually deliver.
 *
 * <p>Shares already promised to a resting sell order are locked and do not count towards
 * what is available. Without that lock the same shares could be sold twice over and the
 * event account would come up short at settlement, so this check is not a policy choice but
 * an arithmetic necessity.</p>
 */
public class InsufficientSharesException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public InsufficientSharesException(String userName,
                                       String optionName,
                                       long requested,
                                       long held,
                                       long lockedInOpenOrders) {
        super("\"" + userName + "\" cannot offer " + requested + " share(s) of \"" + optionName
                + "\": the holding is " + held + " share(s), of which " + lockedInOpenOrders
                + " are already committed to resting sell orders, leaving "
                + (held - lockedInOpenOrders) + " available.");
    }
}
