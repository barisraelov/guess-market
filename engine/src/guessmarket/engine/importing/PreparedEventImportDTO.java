package guessmarket.engine.importing;

import guessmarket.dto.CommissionTypeDTO;
import guessmarket.dto.EventKindDTO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable, engine-internal result of parsing an EX3 events file.
 *
 * <p>Holds data only: no live {@code GuessEvent}, {@code User}, engine interface, or the
 * original {@code byte[]}. It is not a client/network DTO.</p>
 */
public final class PreparedEventImportDTO {

    private final List<PreparedImportedEvent> events;

    PreparedEventImportDTO(List<PreparedImportedEvent> events) {
        this.events = Collections.unmodifiableList(new ArrayList<>(events));
    }

    public List<PreparedImportedEvent> getEvents() {
        return events;
    }

    /**
     * One event ready to be assigned an id and a market maker on commit.
     */
    public static final class PreparedImportedEvent {

        private final String name;
        private final String description;
        private final int commissionPercent;
        private final CommissionTypeDTO commissionType;
        private final String optionOne;
        private final String optionTwo;
        private final EventKindDTO kind;
        private final int liquidityB;
        private final int initialInvestment;
        private final int baseValue;
        private final boolean mintingAllowed;

        PreparedImportedEvent(String name,
                                     String description,
                                     int commissionPercent,
                                     CommissionTypeDTO commissionType,
                                     String optionOne,
                                     String optionTwo,
                                     EventKindDTO kind,
                                     int liquidityB,
                                     int initialInvestment,
                                     int baseValue,
                                     boolean mintingAllowed) {
            this.name = name;
            this.description = description;
            this.commissionPercent = commissionPercent;
            this.commissionType = commissionType;
            this.optionOne = optionOne;
            this.optionTwo = optionTwo;
            this.kind = kind;
            this.liquidityB = liquidityB;
            this.initialInvestment = initialInvestment;
            this.baseValue = baseValue;
            this.mintingAllowed = mintingAllowed;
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

        public String getOptionOne() {
            return optionOne;
        }

        public String getOptionTwo() {
            return optionTwo;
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
}
