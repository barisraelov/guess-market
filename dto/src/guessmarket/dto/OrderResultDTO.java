package guessmarket.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What became of a submitted order: executions, anything left resting, and whether the
 * submitter was blocked as a result.
 */
public final class OrderResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final long orderId;
    private final int eventId;
    private final String optionName;
    private final SideDTO side;
    private final long requestedQuantity;
    private final long executedQuantity;
    private final long restingQuantity;
    private final List<ExecutionLineDTO> executions;
    private final boolean submitterBlocked;
    private final EventDetailsDTO eventAfterOrder;
    private final UserSummaryDTO submitterAfterOrder;

    public OrderResultDTO(long orderId,
                          int eventId,
                          String optionName,
                          SideDTO side,
                          long requestedQuantity,
                          long executedQuantity,
                          long restingQuantity,
                          List<ExecutionLineDTO> executions,
                          boolean submitterBlocked,
                          EventDetailsDTO eventAfterOrder,
                          UserSummaryDTO submitterAfterOrder) {
        this.orderId = orderId;
        this.eventId = eventId;
        this.optionName = optionName;
        this.side = side;
        this.requestedQuantity = requestedQuantity;
        this.executedQuantity = executedQuantity;
        this.restingQuantity = restingQuantity;
        this.executions = Collections.unmodifiableList(new ArrayList<>(executions));
        this.submitterBlocked = submitterBlocked;
        this.eventAfterOrder = eventAfterOrder;
        this.submitterAfterOrder = submitterAfterOrder;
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

    public SideDTO getSide() {
        return side;
    }

    public long getRequestedQuantity() {
        return requestedQuantity;
    }

    public long getExecutedQuantity() {
        return executedQuantity;
    }

    public long getRestingQuantity() {
        return restingQuantity;
    }

    public List<ExecutionLineDTO> getExecutions() {
        return executions;
    }

    public boolean isSubmitterBlocked() {
        return submitterBlocked;
    }

    public boolean isFullyExecuted() {
        return restingQuantity == 0L;
    }

    public EventDetailsDTO getEventAfterOrder() {
        return eventAfterOrder;
    }

    public UserSummaryDTO getSubmitterAfterOrder() {
        return submitterAfterOrder;
    }
}
