package guessmarket.engine.matching;

import java.util.Collections;
import java.util.List;

/**
 * Everything an incoming order is going to do, worked out before any of it is done.
 *
 * <p>Splitting the decision from the change is what makes a multi-fill order atomic without
 * needing a rollback mechanism: the plan is produced by a pure function over the current
 * book, so if anything about the request is wrong it is rejected while the system is still
 * untouched, and once a plan exists every step in it is known to be applicable.</p>
 */
public final class MatchPlan {

    private final List<PlannedFill> fills;
    private final List<PlannedMint> mints;
    private final long quantityToRest;

    MatchPlan(List<PlannedFill> fills, List<PlannedMint> mints, long quantityToRest) {
        this.fills = fills;
        this.mints = mints;
        this.quantityToRest = quantityToRest;
    }

    /** Executions against existing shares, in the order they will happen. */
    public List<PlannedFill> getFills() {
        return Collections.unmodifiableList(fills);
    }

    /** Mints of new shares, in the order they will happen. */
    public List<PlannedMint> getMints() {
        return Collections.unmodifiableList(mints);
    }

    /** What is left of the incoming order and will be added to the book at its own price. */
    public long getQuantityToRest() {
        return quantityToRest;
    }

    public boolean isAnythingExecuted() {
        return !fills.isEmpty() || !mints.isEmpty();
    }

    public long getExecutedQuantity() {
        long executed = 0L;
        for (PlannedFill fill : fills) {
            executed += fill.getQuantity();
        }
        for (PlannedMint mint : mints) {
            executed += mint.getQuantity();
        }
        return executed;
    }
}
