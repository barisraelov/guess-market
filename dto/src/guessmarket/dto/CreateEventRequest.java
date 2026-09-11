package guessmarket.dto;

import java.io.Serializable;

/**
 * Values the UI collected for a newly created event. The creator becomes its market maker.
 */
public final class CreateEventRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String creatorUserName;
    private final String name;
    private final String description;
    private final String optionOne;
    private final String optionTwo;
    private final int commissionPercent;
    private final CommissionTypeDTO commissionType;
    private final EventKindDTO kind;
    private final int liquidityB;
    private final int initialInvestment;
    private final int baseValue;
    private final boolean mintingAllowed;

    public CreateEventRequest(String creatorUserName,
                              String name,
                              String description,
                              String optionOne,
                              String optionTwo,
                              int commissionPercent,
                              CommissionTypeDTO commissionType,
                              EventKindDTO kind,
                              int liquidityB,
                              int initialInvestment,
                              int baseValue,
                              boolean mintingAllowed) {
        this.creatorUserName = creatorUserName;
        this.name = name;
        this.description = description;
        this.optionOne = optionOne;
        this.optionTwo = optionTwo;
        this.commissionPercent = commissionPercent;
        this.commissionType = commissionType;
        this.kind = kind;
        this.liquidityB = liquidityB;
        this.initialInvestment = initialInvestment;
        this.baseValue = baseValue;
        this.mintingAllowed = mintingAllowed;
    }

    public String getCreatorUserName() {
        return creatorUserName;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getOptionOne() {
        return optionOne;
    }

    public String getOptionTwo() {
        return optionTwo;
    }

    public int getCommissionPercent() {
        return commissionPercent;
    }

    public CommissionTypeDTO getCommissionType() {
        return commissionType;
    }

    public EventKindDTO getKind() {
        return kind;
    }

    public int getLiquidityB() {
        return liquidityB;
    }

    public int getInitialInvestment() {
        return initialInvestment;
    }

    public int getBaseValue() {
        return baseValue;
    }

    public boolean isMintingAllowed() {
        return mintingAllowed;
    }
}
