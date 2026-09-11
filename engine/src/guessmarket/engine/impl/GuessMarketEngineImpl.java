package guessmarket.engine.impl;

import guessmarket.dto.CloseResultDTO;
import guessmarket.dto.CreateEventRequest;
import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.EventSummaryDTO;
import guessmarket.dto.ExecutionLineDTO;
import guessmarket.dto.LoadResultDTO;
import guessmarket.dto.OpenResultDTO;
import guessmarket.dto.OrderResultDTO;
import guessmarket.dto.PurchaseResultDTO;
import guessmarket.dto.SideDTO;
import guessmarket.dto.StateFileResultDTO;
import guessmarket.dto.UserDetailsDTO;
import guessmarket.dto.UserEventInvolvementDTO;
import guessmarket.dto.UserSummaryDTO;
import guessmarket.engine.api.GuessMarketEngine;
import guessmarket.engine.exception.EventCreationException;
import guessmarket.engine.exception.NoActiveEventsException;
import guessmarket.engine.exception.NoFileLoadedException;
import guessmarket.engine.loader.JaxbSystemDataLoader;
import guessmarket.engine.loader.SystemDataLoader;
import guessmarket.engine.model.CloseOutcome;
import guessmarket.engine.model.EventParticipation;
import guessmarket.engine.model.ExecutionLine;
import guessmarket.engine.model.GuessEvent;
import guessmarket.engine.model.GuessMarketSystem;
import guessmarket.engine.model.OpenOutcome;
import guessmarket.engine.model.Order;
import guessmarket.engine.model.OrderPlacementOutcome;
import guessmarket.engine.model.PurchaseOutcome;
import guessmarket.engine.model.Side;
import guessmarket.engine.model.User;
import guessmarket.engine.persistence.SerializedSystemStateRepository;
import guessmarket.engine.persistence.SystemStateRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * The Guess Market engine.
 *
 * <p>It holds the currently loaded system and mediates every command against it. It is
 * deliberately passive: it reacts to requests, and it neither knows nor cares which kind
 * of front end issued them.</p>
 */
public class GuessMarketEngineImpl implements GuessMarketEngine {

    private final SystemDataLoader dataLoader;
    private final SystemStateRepository stateRepository;
    private final EventDtoMapper mapper;

    private GuessMarketSystem loadedSystem;

    public GuessMarketEngineImpl() {
        this(new JaxbSystemDataLoader(), new SerializedSystemStateRepository());
    }

    public GuessMarketEngineImpl(SystemDataLoader dataLoader, SystemStateRepository stateRepository) {
        this.dataLoader = dataLoader;
        this.stateRepository = stateRepository;
        this.mapper = new EventDtoMapper();
        this.loadedSystem = null;
    }

    @Override
    public LoadResultDTO loadSystemDetails(String filePath) {
        GuessMarketSystem loaded = dataLoader.load(filePath);
        loadedSystem = loaded;
        return new LoadResultDTO(filePath, loaded.getEventCount(), loaded.getUsers().getUserCount());
    }

    @Override
    public boolean isSystemLoaded() {
        return loadedSystem != null;
    }

    @Override
    public List<EventSummaryDTO> getAllEvents() {
        return mapper.toSummaries(requireLoadedSystem().getEvents());
    }

    @Override
    public List<EventSummaryDTO> getActiveEvents() {
        List<GuessEvent> active = requireLoadedSystem().getActiveEvents();
        if (active.isEmpty()) {
            throw new NoActiveEventsException();
        }
        return mapper.toSummaries(active);
    }

    @Override
    public EventDetailsDTO getEventDetails(int eventId) {
        return mapper.toDetails(requireLoadedSystem().findById(eventId));
    }

    @Override
    public List<UserSummaryDTO> getAllUsers() {
        List<UserSummaryDTO> summaries = new ArrayList<>();
        for (User user : requireLoadedSystem().getUsers().getAll()) {
            summaries.add(mapper.toUserSummary(user));
        }
        return summaries;
    }

    @Override
    public UserDetailsDTO getUserDetails(String userName) {
        GuessMarketSystem system = requireLoadedSystem();
        User user = system.getUsers().require(userName);
        List<UserEventInvolvementDTO> involvements = new ArrayList<>();
        for (GuessEvent event : system.getEvents()) {
            if (event.hasParticipant(user.getName()) || user.isMarketMakerOf(event.getId())) {
                involvements.add(mapper.toInvolvement(event, user));
            }
        }
        return new UserDetailsDTO(mapper.toUserSummary(user), mapper.toLedger(user), involvements);
    }

    @Override
    public UserEventInvolvementDTO getUserEventInvolvement(String userName, int eventId) {
        GuessMarketSystem system = requireLoadedSystem();
        User user = system.getUsers().require(userName);
        return mapper.toInvolvement(system.findById(eventId), user);
    }

    @Override
    public OpenResultDTO openEvent(String userName, int eventId) {
        GuessMarketSystem system = requireLoadedSystem();
        OpenOutcome outcome = system.openEvent(userName, eventId);
        User marketMaker = system.getUsers().require(userName);
        return new OpenResultDTO(
                outcome.getEventId(),
                outcome.getEventName(),
                outcome.getFundedCents(),
                outcome.getPairsMinted(),
                outcome.getRemainderCents(),
                mapper.toDetails(system.findById(eventId)),
                mapper.toUserSummary(marketMaker));
    }

    @Override
    public CloseResultDTO closeEvent(String userName, int eventId, int winningOptionNumber) {
        GuessMarketSystem system = requireLoadedSystem();
        CloseOutcome outcome = system.closeEvent(userName, eventId, winningOptionNumber);
        return new CloseResultDTO(
                outcome.getWinningOptionName(),
                outcome.getTotalWinningShares(),
                outcome.getGrossPayoutCents(),
                outcome.getCommissionToMarketMakerCents(),
                outcome.getLeftoverReturnedToMarketMakerCents(),
                outcome.getCancelledOrderCount(),
                mapper.toDetails(system.findById(eventId)));
    }

    @Override
    public PurchaseResultDTO buyLmsrShares(String userName, int eventId, int optionNumber, long quantity) {
        GuessMarketSystem system = requireLoadedSystem();
        PurchaseOutcome outcome = system.buyLmsrShares(userName, eventId, optionNumber, quantity);
        User buyer = system.getUsers().require(userName);
        return new PurchaseResultDTO(
                outcome.getOptionName(),
                outcome.getQuantity(),
                outcome.getCostCents(),
                outcome.getCommissionCents(),
                buyer.isBlocked(),
                mapper.toDetails(system.findById(eventId)),
                mapper.toUserSummary(buyer));
    }

    @Override
    public OrderResultDTO placeOrder(String userName,
                                     int eventId,
                                     int optionNumber,
                                     SideDTO side,
                                     long quantity,
                                     long priceCents) {
        GuessMarketSystem system = requireLoadedSystem();
        OrderPlacementOutcome outcome = system.placeOrder(userName, eventId, optionNumber,
                Side.fromDto(side), quantity, priceCents);
        User submitter = system.getUsers().require(userName);
        return toOrderResult(system, eventId, outcome, submitter);
    }

    @Override
    public OrderResultDTO cancelOrder(String userName, int eventId, long orderId) {
        GuessMarketSystem system = requireLoadedSystem();
        Order cancelled = system.cancelOrder(userName, eventId, orderId);
        User submitter = system.getUsers().require(userName);
        OrderPlacementOutcome outcome = new OrderPlacementOutcome(
                cancelled.getId(),
                eventId,
                system.findById(eventId).getOptionName(cancelled.getOptionIndex()),
                cancelled.getSide(),
                cancelled.getRemainingQuantity(),
                0L,
                0L,
                List.of());
        return toOrderResult(system, eventId, outcome, submitter);
    }

    @Override
    public EventSummaryDTO createEvent(CreateEventRequest request) {
        GuessMarketSystem system = requireLoadedSystem();
        if (request == null) {
            throw new EventCreationException("no event details were supplied");
        }
        User creator = system.getUsers().require(request.getCreatorUserName());
        if (creator.isBlocked()) {
            throw new guessmarket.engine.exception.UserBlockedException(creator.getName(), creator.getCashCents());
        }
        GuessEvent event = CreatedEventFactory.build(system.nextEventId(), request);
        system.addCreatedEvent(event, creator);
        return mapper.toSummary(event);
    }

    @Override
    public StateFileResultDTO saveSystemState(String pathWithoutExtension) {
        GuessMarketSystem system = requireLoadedSystem();
        String fullPath = stateRepository.save(system, pathWithoutExtension);
        return new StateFileResultDTO(fullPath, system.getEventCount());
    }

    @Override
    public StateFileResultDTO loadSystemState(String pathWithoutExtension) {
        GuessMarketSystem restored = stateRepository.load(pathWithoutExtension);
        loadedSystem = restored;
        return new StateFileResultDTO(
                stateRepository.resolveFullPath(pathWithoutExtension),
                restored.getEventCount());
    }

    private OrderResultDTO toOrderResult(GuessMarketSystem system,
                                         int eventId,
                                         OrderPlacementOutcome outcome,
                                         User submitter) {
        List<ExecutionLineDTO> executions = new ArrayList<>();
        for (ExecutionLine line : outcome.getExecutions()) {
            executions.add(mapper.toExecution(line));
        }
        return new OrderResultDTO(
                outcome.getOrderId(),
                outcome.getEventId(),
                outcome.getOptionName(),
                outcome.getSide().toDTO(),
                outcome.getRequestedQuantity(),
                outcome.getExecutedQuantity(),
                outcome.getRestingQuantity(),
                executions,
                submitter.isBlocked(),
                mapper.toDetails(system.findById(eventId)),
                mapper.toUserSummary(submitter));
    }

    /**
     * Package-private for tests in this package. The public engine API never returns the
     * live system object.
     */
    GuessMarketSystem loadedSystem() {
        return loadedSystem;
    }

    private GuessMarketSystem requireLoadedSystem() {
        if (loadedSystem == null) {
            throw new NoFileLoadedException();
        }
        return loadedSystem;
    }
}
