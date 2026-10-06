package guessmarket.client.fx;

import guessmarket.client.api.ApiException;
import guessmarket.client.api.NetworkException;

import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

/**
 * English text shown on the client. Never dumps raw exception class names.
 */
public final class UiMessages {

    public static final String SERVER_UNREACHABLE =
            "The Guess Market server is not reachable. Please try again.";
    public static final String USER_NAME_REQUIRED = "User name is required.";
    public static final String DEPOSIT_WHOLE_DOLLARS =
            "Deposit amount must be a positive whole number of dollars.";
    public static final String SIGNING_IN = "Signing in...";
    public static final String SIGNING_OUT = "Signing out...";
    public static final String READY = "Ready";
    public static final String UPLOADING = "Uploading events...";
    public static final String DEPOSITING = "Depositing...";
    public static final String OPENING = "Opening event...";
    public static final String CLOSING = "Closing event...";
    public static final String BUYING = "Buying shares...";
    public static final String PLACING = "Placing order...";
    public static final String CANCELLING = "Cancelling order...";
    public static final String QUANTITY_POSITIVE = "Quantity must be a positive whole number.";
    public static final String PRICE_DOLLARS =
            "Price must be a positive dollar amount with up to two decimal places.";
    public static final String OPTION_REQUIRED = "Select an option.";
    public static final String WINNER_REQUIRED = "Select the winning option.";
    public static final String SIDE_REQUIRED = "Select Buy or Sell.";
    public static final String BLOCKED_CANNOT_TRADE = "You are blocked and cannot trade. Deposit is still available.";
    public static final String TRADE_ONLY_ACTIVE = "Trading is available only while the event is Active.";
    public static final String OPEN_ONLY_NOT_STARTED = "Open is available only for a Not started event.";
    public static final String CLOSE_ONLY_ACTIVE = "Close is available only for an Active event.";
    public static final String MM_ONLY = "Only the market maker of this event can use this action.";
    public static final String LMSR_ONLY = "Share purchase is available only on LMSR events.";
    public static final String ORDER_BOOK_ONLY = "Place Order is available only on Order Book events.";
    public static final String OWN_ORDERS_ONLY = "You can cancel only your own orders.";
    public static final String AVAILABLE_HINT =
            "This Active event is available. Trade on the Events tab to become a participant.";
    public static final String CLOSED_NO_TRADE = "This event is closed. Trading is not available.";
    public static final String SESSION_ENDED =
            "Your session is no longer valid. Please sign in again.";

    private UiMessages() {
    }

    public static String of(Throwable error) {
        Throwable current = unwrap(error);
        if (current instanceof ApiException || current instanceof NetworkException) {
            String message = current.getMessage();
            if (message != null && !message.isBlank()) {
                return message;
            }
        }
        return SERVER_UNREACHABLE;
    }

    public static boolean unauthorized(Throwable error) {
        Throwable current = unwrap(error);
        return current instanceof ApiException api && api.status() == 401;
    }

    public static Throwable unwrap(Throwable error) {
        Throwable current = error;
        while (current != null && current.getCause() != null && current != current.getCause()
                && (current instanceof CompletionException || current instanceof ExecutionException)) {
            current = current.getCause();
        }
        return current;
    }
}
