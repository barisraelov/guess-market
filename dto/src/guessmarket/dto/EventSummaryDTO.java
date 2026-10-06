package guessmarket.dto;

import java.io.Serializable;
import java.util.List;

/**
 * A read-only snapshot of the descriptive details of an event.
 */
public final class EventSummaryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String description;
    private EventKindDTO kind;
    private int commissionPercent;
    private CommissionTypeDTO commissionType;
    private List<String> optionNames;
    private EventStatusDTO status;
    private long accountBalanceCents;
    private String marketMakerName;

    public EventSummaryDTO() {
    }

    public EventSummaryDTO(int id,
                           String name,
                           String description,
                           EventKindDTO kind,
                           int commissionPercent,
                           CommissionTypeDTO commissionType,
                           List<String> optionNames,
                           EventStatusDTO status,
                           long accountBalanceCents,
                           String marketMakerName) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.kind = kind;
        this.commissionPercent = commissionPercent;
        this.commissionType = commissionType;
        this.optionNames = DtoLists.copy(optionNames);
        this.status = status;
        this.accountBalanceCents = accountBalanceCents;
        this.marketMakerName = marketMakerName;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public EventKindDTO getKind() {
        return kind;
    }

    public int getCommissionPercent() {
        return commissionPercent;
    }

    public CommissionTypeDTO getCommissionType() {
        return commissionType;
    }

    public List<String> getOptionNames() {
        return DtoLists.view(optionNames);
    }

    public EventStatusDTO getStatus() {
        return status;
    }

    public long getAccountBalanceCents() {
        return accountBalanceCents;
    }

    public String getMarketMakerName() {
        return marketMakerName;
    }
}
