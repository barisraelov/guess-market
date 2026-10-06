package guessmarket.server;

import guessmarket.engine.exception.EventClosedException;
import guessmarket.engine.exception.EventNotFoundException;
import guessmarket.engine.exception.EventNotTradeableException;
import guessmarket.engine.exception.EventStatusTransitionException;
import guessmarket.engine.exception.GuessMarketException;
import guessmarket.engine.exception.NotMarketMakerException;
import guessmarket.engine.exception.NotOrderOwnerException;
import guessmarket.engine.exception.OrderNotFoundException;
import guessmarket.engine.exception.UserBlockedException;

/**
 * Maps engine failures to HTTP statuses. Matching is by exception type only, never by
 * message text, stack traces, or class-name strings in the response body.
 */
public final class HttpExceptionMapping {

    private HttpExceptionMapping() {
    }

    public static int status(GuessMarketException error) {
        if (error instanceof NotMarketMakerException
                || error instanceof UserBlockedException
                || error instanceof NotOrderOwnerException) {
            return 403;
        }
        if (error instanceof EventNotFoundException
                || error instanceof OrderNotFoundException) {
            return 404;
        }
        if (error instanceof EventStatusTransitionException
                || error instanceof EventNotTradeableException
                || error instanceof EventClosedException) {
            return 409;
        }
        return 400;
    }
}
