package guessmarket.engine.exception;

/**
 * Raised when a user who has been blocked tries to do anything at all.
 *
 * <p>A user is blocked the moment his balance goes below zero. The overdraft itself is
 * allowed and reported - that is what the exercise asks for - but from that point on he
 * cannot act, and any orders he had resting in a book were cancelled at the same moment.</p>
 */
public class UserBlockedException extends GuessMarketException {

    private static final long serialVersionUID = 1L;

    public UserBlockedException(String userName, long balanceCents) {
        super("\"" + userName + "\" is blocked and cannot perform any action, because the account went"
                + " into overdraft and now stands at " + balanceCents + " cents.");
    }
}
