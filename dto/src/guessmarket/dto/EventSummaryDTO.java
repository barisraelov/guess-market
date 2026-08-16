package guessmarket.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A read-only snapshot of the descriptive details of an event; this is what command 2
 * displays and what every event selection list is built from.
 */
public final class EventSummaryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private final String name;
    private final String description;
    private final int commissionPercent;
    private final CommissionTypeDTO commissionType;
    private final List<String> optionNames;
    private final EventStatusDTO status;

    public EventSummaryDTO(int id,
                           String name,
                           String description,
                           int commissionPercent,
                           CommissionTypeDTO commissionType,
                           List<String> optionNames,
                           EventStatusDTO status) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.commissionPercent = commissionPercent;
        this.commissionType = commissionType;
        this.optionNames = Collections.unmodifiableList(new ArrayList<>(optionNames));
        this.status = status;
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
}
