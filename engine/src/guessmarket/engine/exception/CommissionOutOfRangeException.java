package guessmarket.engine.exception;

/**
 * An event declares a commission percentage outside the permitted 0..90 range.
 */
public class CommissionOutOfRangeException extends XmlContentException {

    private static final long serialVersionUID = 1L;

    private final int actualCommission;

    public CommissionOutOfRangeException(String filePath,
                                         int eventId,
                                         String eventName,
                                         int actualCommission) {
        super(filePath, "Event " + eventId + " (\"" + eventName + "\") declares a commission of "
                + actualCommission + "%, which is out of range. "
                + "The commission must be a whole number between 0 and 90 (inclusive).");
        this.actualCommission = actualCommission;
    }

    public int getActualCommission() {
        return actualCommission;
    }
}
