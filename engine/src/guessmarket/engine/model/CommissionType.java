package guessmarket.engine.model;

import guessmarket.dto.CommissionTypeDTO;

/**
 * How an event collects its commission.
 */
public enum CommissionType {

    /** Charged on top of every purchase, paid by the buyer. */
    ON_PURCHASE("on-purchase", CommissionTypeDTO.ON_PURCHASE),

    /** Deducted from the winners' payout when the event is decided. */
    ON_CLOSE("on-close", CommissionTypeDTO.ON_CLOSE);

    private final String xmlValue;
    private final CommissionTypeDTO dto;

    CommissionType(String xmlValue, CommissionTypeDTO dto) {
        this.xmlValue = xmlValue;
        this.dto = dto;
    }

    public CommissionTypeDTO toDTO() {
        return dto;
    }

    public static CommissionType fromDto(CommissionTypeDTO value) {
        if (value == null) {
            return null;
        }
        for (CommissionType type : values()) {
            if (type.dto == value) {
                return type;
            }
        }
        return null;
    }

    /**
     * Resolves the value that appeared in the XML, ignoring case and surrounding blanks.
     *
     * @return the matching type, or {@code null} when the value is not recognised
     */
    public static CommissionType fromXmlValue(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        for (CommissionType type : values()) {
            if (type.xmlValue.equalsIgnoreCase(normalized)) {
                return type;
            }
        }
        return null;
    }
}
