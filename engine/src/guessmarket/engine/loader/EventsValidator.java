package guessmarket.engine.loader;

import guessmarket.engine.exception.CommissionOutOfRangeException;
import guessmarket.engine.exception.DuplicateEventIdException;
import guessmarket.engine.exception.DuplicateUserNameException;
import guessmarket.engine.exception.InvalidEventDataException;
import guessmarket.engine.exception.InvalidOptionsException;
import guessmarket.engine.exception.InvalidOrderBookDataException;
import guessmarket.engine.exception.InvalidUserDataException;
import guessmarket.engine.exception.MarketMakerCountException;
import guessmarket.engine.exception.MarketMakerReferenceException;
import guessmarket.engine.generated.Commission;
import guessmarket.engine.generated.Event;
import guessmarket.engine.generated.GMEvent;
import guessmarket.engine.generated.GMLMSR;
import guessmarket.engine.generated.GMMethod;
import guessmarket.engine.generated.GMOptions;
import guessmarket.engine.generated.GMOrderBook;
import guessmarket.engine.generated.GMUser;
import guessmarket.engine.generated.GuessMarket;
import guessmarket.engine.model.CommissionType;
import guessmarket.engine.model.Names;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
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
        List<GMUser> users = extractUsers(guessMarket);
        validateUniqueIds(events);
        for (GMEvent event : events) {
            validateEvent(event);
        }
        validateUsers(users, events);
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

    private List<GMUser> extractUsers(GuessMarket guessMarket) {
        if (guessMarket.getGMUsers() == null || guessMarket.getGMUsers().getGMUser() == null
                || guessMarket.getGMUsers().getGMUser().isEmpty()) {
            throw new InvalidEventDataException(filePath, "it does not define even a single user");
        }
        return guessMarket.getGMUsers().getGMUser();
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
        Commission commission = event.getCommission();
        if (commission == null) {
            throw new InvalidEventDataException(filePath, id, nameForMessages, "it has no commission element");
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
        GMOrderBook orderBook = method.getGMOrderBook();
        if (lmsr == null && orderBook == null) {
            throw new InvalidEventDataException(filePath, id, nameForMessages,
                    "it defines neither an LMSR section nor an order-book section");
        }
        if (lmsr != null && orderBook != null) {
            throw new InvalidEventDataException(filePath, id, nameForMessages,
                    "it defines both an LMSR section and an order-book section");
        }
        if (lmsr != null && lmsr.getB() <= 0) {
            throw new InvalidEventDataException(filePath, id, nameForMessages,
                    "its liquidity value b is " + lmsr.getB() + ", but it must be a positive whole number");
        }
        if (orderBook != null) {
            validateOrderBook(orderBook, id, nameForMessages);
        }
    }

    private void validateOrderBook(GMOrderBook orderBook, int id, String nameForMessages) {
        if (orderBook.getInitial() < 0) {
            throw new InvalidOrderBookDataException(filePath, id, nameForMessages,
                    "its initial investment is " + orderBook.getInitial()
                            + ", but it must be zero or a positive whole number");
        }
        if (orderBook.getD() <= 0) {
            throw new InvalidOrderBookDataException(filePath, id, nameForMessages,
                    "its base value d is " + orderBook.getD() + ", but it must be a positive whole number");
        }
        String allowMint = XmlFieldReader.trimmed(orderBook.getAllowMint());
        if (!"true".equalsIgnoreCase(allowMint) && !"false".equalsIgnoreCase(allowMint)) {
            throw new InvalidOrderBookDataException(filePath, id, nameForMessages,
                    "its allow-mint value \"" + allowMint + "\" is not recognised");
        }
    }

    private void validateUsers(List<GMUser> users, List<GMEvent> events) {
        Map<String, String> displayNameByKey = new LinkedHashMap<>();
        Map<Integer, String> eventNameById = new HashMap<>();
        for (GMEvent event : events) {
            eventNameById.put(event.getId(), XmlFieldReader.nameForMessages(event));
        }
        Map<Integer, List<String>> marketMakersByEventId = new HashMap<>();
        for (GMEvent event : events) {
            marketMakersByEventId.put(event.getId(), new ArrayList<>());
        }

        for (GMUser user : users) {
            String displayName = Names.display(user.getName());
            String key = Names.key(user.getName());
            if (key.isEmpty()) {
                throw new InvalidUserDataException(filePath, "<unnamed>", "the name is empty");
            }
            String previous = displayNameByKey.put(key, displayName);
            if (previous != null) {
                throw new DuplicateUserNameException(filePath, previous, displayName);
            }
            if (user.getInitialCash() <= 0) {
                throw new InvalidUserDataException(filePath, displayName,
                        "the opening cash balance is " + user.getInitialCash()
                                + ", but it must be a positive whole number");
            }
            if (user.getGMMarketMaker() == null) {
                continue;
            }
            for (Event reference : user.getGMMarketMaker().getEvent()) {
                int eventId = reference.getId();
                if (!eventNameById.containsKey(eventId)) {
                    throw new MarketMakerReferenceException(filePath, displayName, eventId);
                }
                marketMakersByEventId.get(eventId).add(displayName);
            }
        }

        for (GMEvent event : events) {
            List<String> makers = marketMakersByEventId.get(event.getId());
            if (makers.size() != 1) {
                throw new MarketMakerCountException(filePath, event.getId(),
                        XmlFieldReader.nameForMessages(event), makers);
            }
        }
    }
}
