package guessmarket.dto;

import java.io.Serializable;
import java.util.List;

/**
 * What became of a submitted order: executions, anything left resting, and whether the
 * submitter was blocked as a result.
 */
public final class OrderResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private long orderId;
    private int eventId;
    private String optionName;
    private SideDTO side;
    private long requestedQuantity;
    private long executedQuantity;
    private long restingQuantity;
    private List<ExecutionLineDTO> executions;
    private boolean submitterBlocked;
    private EventDetailsDTO eventAfterOrder;
    private UserSummaryDTO submitterAfterOrder;

    public OrderResultDTO() {
    }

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
        this.executions = DtoLists.copy(executions);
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
        return DtoLists.view(executions);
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
