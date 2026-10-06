package guessmarket.engine.matching;

import guessmarket.engine.model.Order;
import guessmarket.engine.model.OrderBook;
import guessmarket.engine.model.Side;
import guessmarket.engine.money.Cents;

import java.util.ArrayList;
import java.util.List;

/**
 * Works out what an incoming order will do, without doing any of it.
 *
 * <p>The engine holds no state and changes nothing, which is what lets it be tested on its
 * own and what makes the caller's job simply "apply this list". The order of business for an
 * incoming order is fixed:</p>
 *
 * <ol>
 *   <li>match against the opposite side of its <em>own</em> option, best price first;</li>
 *   <li>if it is a buy and anything is left, try to mint new shares against resting buy
 *       orders on the <em>other</em> option;</li>
 *   <li>whatever still remains rests in the book at its own price.</li>
 * </ol>
 *
 * <p>Matching genuinely comes before minting, and the simulator shows exactly why: when
 * Alice bids 0.62 for YES the cheapest YES ask is 0.65, so no ordinary match is possible,
 * and only then does the engine reach across to Carol's resting 0.42 NO bid and mint.</p>
 */
public final class MatchingEngine {

    private MatchingEngine() {
    }

    /**
     * @param ownBook      the book of the option the incoming order is for
     * @param oppositeBook the book of the other option, used for minting
     * @param incoming     the order being submitted; it is only read
     */
    public static MatchPlan plan(OrderBook ownBook,
                                 OrderBook oppositeBook,
                                 Order incoming,
                                 long baseValueCents,
                                 boolean mintingAllowed) {
        List<PlannedFill> fills = new ArrayList<>();
        List<PlannedMint> mints = new ArrayList<>();

        long remaining = matchAgainstOwnBook(ownBook, incoming, fills);
        if (mintingAllowed && incoming.getSide() == Side.BUY && remaining > 0L) {
            remaining = mintAgainstOppositeBook(oppositeBook, incoming, baseValueCents, remaining, mints);
        }
        return new MatchPlan(fills, mints, remaining);
    }

    /**
     * Walks the opposite side of the order's own book, taking the best price available and,
     * within a price level, whoever was there first. A price level that is not good enough
     * ends the walk, because the book is sorted so nothing behind it can be better.
     */
    private static long matchAgainstOwnBook(OrderBook ownBook, Order incoming, List<PlannedFill> fills) {
        boolean incomingIsBuyer = incoming.getSide() == Side.BUY;
        List<Order> candidates = incomingIsBuyer ? ownBook.getAsks() : ownBook.getBids();
        long remaining = incoming.getRemainingQuantity();

        for (Order resting : candidates) {
            if (remaining == 0L) {
                break;
            }
            boolean priceAcceptable = incomingIsBuyer
                    ? resting.getPriceCents() <= incoming.getPriceCents()
                    : resting.getPriceCents() >= incoming.getPriceCents();
            if (!priceAcceptable) {
                break;
            }

            long quantity = Math.min(remaining, resting.getRemainingQuantity());
            fills.add(new PlannedFill(resting, quantity, resting.getPriceCents(), incomingIsBuyer));
            remaining -= quantity;
        }
        return remaining;
    }

    /**
     * Looks for resting buy orders on the other option whose price, added to the incoming
     * order's, reaches the base value. The highest such bid is taken first, which is both
     * consistent with ordinary matching and best for the incoming buyer, since the more the
     * other side pays the less is left for him to complete.
     *
     * <p>The threshold is "at least the base value", following the appendix, which describes
     * a combined sum "that reaches (at least) the base amount". The requirements chapter says
     * "greater than" instead; at exactly the base value the mint is perfectly balanced and
     * there is no reason to refuse it.</p>
     */
    private static long mintAgainstOppositeBook(OrderBook oppositeBook,
                                                Order incoming,
                                                long baseValueCents,
                                                long remainingToStart,
                                                List<PlannedMint> mints) {
        long remaining = remainingToStart;

        for (Order restingBid : oppositeBook.getBids()) {
            if (remaining == 0L) {
                break;
            }
            long combined = Cents.plus(incoming.getPriceCents(), restingBid.getPriceCents());
            if (combined < baseValueCents) {
                // Bids run from the highest price down, so nothing further along can qualify.
                break;
            }

            long quantity = Math.min(remaining, restingBid.getRemainingQuantity());
            long incomingPays = Cents.minus(baseValueCents, restingBid.getPriceCents());
            mints.add(new PlannedMint(restingBid, quantity, restingBid.getPriceCents(), incomingPays));
            remaining -= quantity;
        }
        return remaining;
    }
}
