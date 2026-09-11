package guessmarket.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A read-only snapshot of the descriptive details of an event.
 */
public final class EventSummaryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private final String name;
    private final String description;
    private final EventKindDTO kind;
    private final int commissionPercent;
    private final CommissionTypeDTO commissionType;
    private final List<String> optionNames;
    private final EventStatusDTO status;
    private final long accountBalanceCents;
    private final String marketMakerName;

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
        this.optionNames = Collections.unmodifiableList(new ArrayList<>(optionNames));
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
        return optionNames;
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
