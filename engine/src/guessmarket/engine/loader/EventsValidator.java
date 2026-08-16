package guessmarket.engine.loader;

import guessmarket.engine.exception.CommissionOutOfRangeException;
import guessmarket.engine.exception.DuplicateEventIdException;
import guessmarket.engine.exception.InvalidEventDataException;
import guessmarket.engine.exception.InvalidOptionsException;
import guessmarket.engine.generated.Comision;
import guessmarket.engine.generated.GMEvent;
import guessmarket.engine.generated.GMLMSR;
import guessmarket.engine.generated.GMMethod;
import guessmarket.engine.generated.GMOptions;
import guessmarket.engine.generated.GuessMarket;
import guessmarket.engine.model.CommissionType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Checks that a parsed system details file makes sense for the application.
 *
 * <p>The file is guaranteed to match the schema, but not to be usable: ids can collide,
 * commissions can be out of range, and values the schema types loosely can still be empty
 * or nonsensical. Each problem is reported through a dedicated exception carrying enough
 * detail for the user to go and fix the file.</p>
 */
public class EventsValidator {

    private static final int MIN_COMMISSION = 0;
    private static final int MAX_COMMISSION = 90;
    private static final int REQUIRED_OPTION_COUNT = 2;

    private final String filePath;

    public EventsValidator(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Validates the whole file, stopping at the first problem found.
     *
     * @throws guessmarket.engine.exception.XmlContentException when the content is unusable
     */
    public void validate(GuessMarket guessMarket) {
        List<GMEvent> events = extractEvents(guessMarket);
        validateUniqueIds(events);
        for (GMEvent event : events) {
            validateEvent(event);
        }
    }

    private List<GMEvent> extractEvents(GuessMarket guessMarket) {
        if (guessMarket == null || guessMarket.getGMEvents() == null) {
            throw new InvalidEventDataException(filePath, "it does not contain a GM-events section");
        }
        List<GMEvent> events = guessMarket.getGMEvents().getGMEvent();
        if (events == null || events.isEmpty()) {
            throw new InvalidEventDataException(filePath, "it does not define even a single event");
        }
        return events;
    }

    private void validateUniqueIds(List<GMEvent> events) {
        Map<Integer, String> nameByAlreadySeenId = new HashMap<>();
        for (GMEvent event : events) {
            String eventName = XmlFieldReader.nameForMessages(event);
            String previousName = nameByAlreadySeenId.put(event.getId(), eventName);
            if (previousName != null) {
                throw new DuplicateEventIdException(filePath, event.getId(), previousName, eventName);
            }
        }
    }

    private void validateEvent(GMEvent event) {
        int id = event.getId();
        String name = XmlFieldReader.eventName(event);
        String nameForMessages = XmlFieldReader.nameForMessages(event);

        if (name.isEmpty()) {
            throw new InvalidEventDataException(filePath, id, nameForMessages, "its name is empty");
        }
        if (XmlFieldReader.trimmed(event.getDescription()).isEmpty()) {
            throw new InvalidEventDataException(filePath, id, nameForMessages, "its description is empty");
        }

        validateCommission(event, id, nameForMessages);
        validateOptions(event, id, nameForMessages);
        validateTradingMethod(event, id, nameForMessages);
    }

    private void validateCommission(GMEvent event, int id, String nameForMessages) {
        Comision commission = event.getComision();
        if (commission == null) {
            throw new InvalidEventDataException(filePath, id, nameForMessages, "it has no comision element");
        }
        if (commission.getValue() < MIN_COMMISSION || commission.getValue() > MAX_COMMISSION) {
            throw new CommissionOutOfRangeException(filePath, id, nameForMessages, commission.getValue());
        }
        if (CommissionType.fromXmlValue(commission.getType()) == null) {
            throw new InvalidEventDataException(filePath, id, nameForMessages,
                    "its commission type \"" + XmlFieldReader.trimmed(commission.getType())
                            + "\" is not recognised - it must be either on-purchase or on-close");
        }
    }

    private void validateOptions(GMEvent event, int id, String nameForMessages) {
        GMOptions options = event.getGMOptions();
        if (options == null || options.getGMOption() == null) {
            throw new InvalidOptionsException(filePath, id, nameForMessages, "no options are defined");
        }

        List<String> optionNames = options.getGMOption();
        if (optionNames.size() != REQUIRED_OPTION_COUNT) {
            throw new InvalidOptionsException(filePath, id, nameForMessages,
                    "it defines " + optionNames.size() + " option(s)");
        }

        String first = XmlFieldReader.trimmed(optionNames.get(0));
        String second = XmlFieldReader.trimmed(optionNames.get(1));
        if (first.isEmpty() || second.isEmpty()) {
            throw new InvalidOptionsException(filePath, id, nameForMessages, "one of the option names is empty");
        }
        if (first.equalsIgnoreCase(second)) {
            throw new InvalidOptionsException(filePath, id, nameForMessages,
                    "both options are called \"" + first + "\", so they cannot be told apart");
        }
    }

    private void validateTradingMethod(GMEvent event, int id, String nameForMessages) {
        GMMethod method = event.getGMMethod();
        if (method == null) {
            throw new InvalidEventDataException(filePath, id, nameForMessages, "it defines no trading method");
        }
        GMLMSR lmsr = method.getGMLMSR();
        if (lmsr == null) {
            throw new InvalidEventDataException(filePath, id, nameForMessages,
                    "it defines no GM-LMSR section - LMSR is the only trading method supported in this exercise");
        }
        if (lmsr.getB() <= 0) {
            throw new InvalidEventDataException(filePath, id, nameForMessages,
                    "its liquidity value b is " + lmsr.getB() + ", but it must be a positive whole number");
        }
    }
}
