package guessmarket.engine.model;

import guessmarket.dto.UserNameLimits;
import guessmarket.engine.exception.ArithmeticOverflowException;
import guessmarket.engine.exception.EmptyUserNameException;
import guessmarket.engine.exception.EventNotFoundException;
import guessmarket.engine.exception.InvalidDepositException;
import guessmarket.engine.exception.UserNameTooLongException;
import guessmarket.engine.exception.WrongTradingMethodException;
import guessmarket.engine.money.Cents;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Everything currently in memory: the events, the users, and a note of where they came from.
 *
 * <p>An exercise-2 file load still replaces the instance. Exercise-3 registration, deposit
 * and event import mutate this instance, appending events rather than replacing them.</p>
 */
public class GuessMarketSystem implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String sourceFilePath;
    private final List<GuessEvent> events;
    private final UserRegistry users;

    public static GuessMarketSystem empty() {
        return new GuessMarketSystem("", List.of(), new UserRegistry(), Map.of());
    }

    public GuessMarketSystem(String sourceFilePath,
                             List<GuessEvent> events,
                             UserRegistry users,
                             Map<Integer, String> marketMakerByEventId) {
        this.sourceFilePath = sourceFilePath;
        this.events = new ArrayList<>(events);
        this.users = users;
        for (Map.Entry<Integer, String> assignment : marketMakerByEventId.entrySet()) {
            GuessEvent event = findById(assignment.getKey());
            User marketMaker = users.require(assignment.getValue());
            event.setMarketMaker(marketMaker.getName());
            marketMaker.addMarketMakerEvent(event.getId());
        }
    }

    public String getSourceFilePath() {
        return sourceFilePath;
    }

    public UserRegistry getUsers() {
        return users;
    }

    public List<GuessEvent> getEvents() {
        return Collections.unmodifiableList(events);
    }

    public List<GuessEvent> getActiveEvents() {
        List<GuessEvent> active = new ArrayList<>();
        for (GuessEvent event : events) {
            if (event.isActive()) {
                active.add(event);
            }
        }
        return Collections.unmodifiableList(active);
    }

    public GuessEvent findById(int eventId) {
        for (GuessEvent event : events) {
            if (event.getId() == eventId) {
                return event;
            }
        }
        throw new EventNotFoundException(eventId);
    }

    public int getEventCount() {
        return events.size();
    }

    public long getTotalMoneyCents() {
        long total = users.getTotalCashCents();
        for (GuessEvent event : events) {
            total = Cents.plus(total, event.getAccount().getBalanceCents());
        }
        return total;
    }

    public User registerOrGetUser(String rawName) {
        String display = Names.display(rawName);
        if (display.isEmpty()) {
            throw new EmptyUserNameException();
        }
        if (UserNameLimits.tooLong(display)) {
            throw new UserNameTooLongException();
        }
        User existing = users.find(display);
        if (existing != null) {
            return existing;
        }
        User created = new User(display, 0L);
        users.add(created);
        return created;
    }

    public User deposit(String userName, long amountCents) {
        if (amountCents <= 0L) {
            throw new InvalidDepositException(amountCents);
        }
        User user = users.require(userName);
        try {
            user.credit(amountCents, "Deposit of " + amountCents + " cents");
        } catch (ArithmeticOverflowException | ArithmeticException ex) {
            throw new InvalidDepositException(
                    "Deposit of " + amountCents + " cents would overflow the account of \""
                            + user.getName() + "\".", ex);
        }
        return user;
    }

    public Set<String> eventNameKeys() {
        Set<String> keys = new LinkedHashSet<>();
        for (GuessEvent event : events) {
            keys.add(Names.key(event.getName()));
        }
        return Collections.unmodifiableSet(keys);
    }

    public String eventDisplayNameForKey(String key) {
        for (GuessEvent event : events) {
            if (Names.key(event.getName()).equals(key)) {
                return event.getName();
            }
        }
        return null;
    }

    public OpenOutcome openEvent(String userName, int eventId) {
        User actor = users.require(userName);
        OpenOutcome outcome = findById(eventId).open(actor);
        enforceOverdrafts();
        return outcome;
    }

    public CloseOutcome closeEvent(String userName, int eventId, int winningOptionNumber) {
        User actor = users.require(userName);
        CloseOutcome outcome = findById(eventId).close(actor, winningOptionNumber, users);
        enforceOverdrafts();
        return outcome;
    }

    public PurchaseOutcome buyLmsrShares(String userName, int eventId, int optionNumber, long quantity) {
        GuessEvent event = findById(eventId);
        if (!(event instanceof LmsrEvent lmsrEvent)) {
            throw new WrongTradingMethodException(event.getId(), event.getName(), event.getKind(),
                    "buying at the market price");
        }
        User buyer = users.require(userName);
        PurchaseOutcome outcome = lmsrEvent.buy(buyer, optionNumber, quantity, users);
        enforceOverdrafts();
        return outcome;
    }

    public OrderPlacementOutcome placeOrder(String userName,
                                            int eventId,
                                            int optionNumber,
                                            Side side,
                                            long quantity,
                                            long priceCents) {
        GuessEvent event = findById(eventId);
        if (!(event instanceof OrderBookEvent orderBookEvent)) {
            throw new WrongTradingMethodException(event.getId(), event.getName(), event.getKind(),
                    "submitting a priced order");
        }
        User actor = users.require(userName);
        OrderPlacementOutcome outcome = orderBookEvent.placeOrder(actor, optionNumber, side, quantity,
                priceCents, users);
        enforceOverdrafts();
        return outcome;
    }

    public GuessEvent addCreatedEvent(GuessEvent event, User marketMaker) {
        events.add(event);
        event.setMarketMaker(marketMaker.getName());
        marketMaker.addMarketMakerEvent(event.getId());
        return event;
    }

    public int nextEventId() {
        int next = 1;
        for (GuessEvent event : events) {
            if (event.getId() >= next) {
                next = Math.addExact(event.getId(), 1);
            }
        }
        return next;
    }

    public Order cancelOrder(String userName, int eventId, long orderId) {
        GuessEvent event = findById(eventId);
        if (!(event instanceof OrderBookEvent orderBookEvent)) {
            throw new WrongTradingMethodException(event.getId(), event.getName(), event.getKind(),
                    "cancelling an order");
        }
        User actor = users.require(userName);
        return orderBookEvent.cancelOrder(actor, orderId);
    }

    /**
     * Any user whose cash has gone below zero is blocked from this moment, and every order
     * they still have resting anywhere is torn up. The overdraft itself is left in place.
     */
    public void enforceOverdrafts() {
        for (User user : users.getAll()) {
            if (user.getCashCents() < 0L && !user.isBlocked()) {
                user.block();
                for (GuessEvent event : events) {
                    event.cancelRestingOrdersOf(user.getKey());
                }
            }
        }
    }
}