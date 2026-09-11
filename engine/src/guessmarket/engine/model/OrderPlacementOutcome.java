package guessmarket.engine.model;

import java.util.Collections;
import java.util.List;

/**
 * What became of a submitted order: what executed straight away, and what is now waiting in
 * the book.
 */
public class OrderPlacementOutcome {

    private final long orderId;
    private final int eventId;
    private final String optionName;
    private final Side side;
    private final long requestedQuantity;
    private final long executedQuantity;
    private final long restingQuantity;
    private final List<ExecutionLine> executions;

    public OrderPlacementOutcome(long orderId,
                                 int eventId,
                                 String optionName,
                                 Side side,
                                 long requestedQuantity,
                                 long executedQuantity,
                                 long restingQuantity,
                                 List<ExecutionLine> executions) {
        this.orderId = orderId;
        this.eventId = eventId;
        this.optionName = optionName;
        this.side = side;
        this.requestedQuantity = requestedQuantity;
        this.executedQuantity = executedQuantity;
        this.restingQuantity = restingQuantity;
        this.executions = executions;
    }

    public long getOrderId() {
        return orderId;
    }

    public int getEventId() {
        return eventId;
    }

    public String getOptionName() {
        return optionName;
    }

    public Side getSide() {
        return side;
    }

    public long getRequestedQuantity() {
        return requestedQuantity;
    }

    public long getExecutedQuantity() {
        return executedQuantity;
    }

    /** What is left over and now waits in the book at the order's own price. */
    public long getRestingQuantity() {
        return restingQuantity;
    }

    public List<ExecutionLine> getExecutions() {
        return Collections.unmodifiableList(executions);
    }

    public boolean isFullyExecuted() {
        return restingQuantity == 0L;
    }
}
