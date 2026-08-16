package guessmarket.engine.impl;

import guessmarket.dto.CloseResultDTO;
import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.EventSummaryDTO;
import guessmarket.dto.LoadResultDTO;
import guessmarket.dto.PurchaseRequestDTO;
import guessmarket.dto.PurchaseResultDTO;
import guessmarket.dto.StateFileResultDTO;
import guessmarket.engine.api.GuessMarketEngine;
import guessmarket.engine.exception.NoActiveEventsException;
import guessmarket.engine.exception.NoFileLoadedException;
import guessmarket.engine.loader.JaxbSystemDataLoader;
import guessmarket.engine.loader.SystemDataLoader;
import guessmarket.engine.model.CloseOutcome;
import guessmarket.engine.model.GuessEvent;
import guessmarket.engine.model.GuessMarketSystem;
import guessmarket.engine.model.PurchaseOutcome;
import guessmarket.engine.persistence.SerializedSystemStateRepository;
import guessmarket.engine.persistence.SystemStateRepository;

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
        // The loader either hands back a complete set of events or throws, so the
        // assignment below is the single moment the previous system is discarded.
        List<GuessEvent> events = dataLoader.load(filePath);
        loadedSystem = new GuessMarketSystem(filePath, events);

        return new LoadResultDTO(
                filePath,
                loadedSystem.getEventCount(),
                loadedSystem.getTotalSubsidyInvested());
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
    public PurchaseResultDTO participateInEvent(PurchaseRequestDTO request) {
        GuessEvent event = requireLoadedSystem().findById(request.getEventId());
        PurchaseOutcome outcome = event.buy(request.getOptionNumber(), request.getQuantity());

        return new PurchaseResultDTO(
                outcome.getOptionName(),
                outcome.getQuantity(),
                outcome.getSharesCost(),
                outcome.getCommission(),
                mapper.toDetails(event));
    }

    @Override
    public CloseResultDTO closeEvent(int eventId, int winningOptionNumber) {
        GuessEvent event = requireLoadedSystem().findById(eventId);
        CloseOutcome outcome = event.close(winningOptionNumber);

        return new CloseResultDTO(
                outcome.getWinningOptionName(),
                outcome.getWinningShares(),
                outcome.getGrossPayout(),
                outcome.getClosingCommission(),
                outcome.getNetPaidToWinners(),
                mapper.toDetails(event));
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

    private GuessMarketSystem requireLoadedSystem() {
        if (loadedSystem == null) {
            throw new NoFileLoadedException();
        }
        return loadedSystem;
    }
}
