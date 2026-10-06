package guessmarket.engine.api;

import guessmarket.dto.CloseResultDTO;
import guessmarket.dto.CreateEventRequest;
import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.EventSummaryDTO;
import guessmarket.dto.LoadResultDTO;
import guessmarket.dto.OpenResultDTO;
import guessmarket.dto.OrderResultDTO;
import guessmarket.dto.PurchaseResultDTO;
import guessmarket.dto.SideDTO;
import guessmarket.dto.StateFileResultDTO;
import guessmarket.dto.UploadResultDTO;
import guessmarket.dto.UserDetailsDTO;
import guessmarket.dto.UserEventInvolvementDTO;
import guessmarket.dto.UserSummaryDTO;
import guessmarket.engine.importing.PreparedEventImportDTO;

import java.util.List;

/**
 * Everything a user interface is allowed to ask of the Guess Market system.
 *
 * <p>The engine is passive: it reacts to requests, answers exclusively in data transfer
 * objects, and never exposes its own objects. Problems are reported by throwing subclasses
 * of {@link guessmarket.engine.exception.GuessMarketException}.</p>
 *
 * <p>Exercise 3 starts with an empty system: event queries return empty lists, and users
 * are created through {@link #registerOrGetUser(String)}. The engine does not track who
 * is online; that is a server concern.</p>
 */
public interface GuessMarketEngine {

    LoadResultDTO loadSystemDetails(String filePath);

    boolean isSystemLoaded();

    List<EventSummaryDTO> getAllEvents();

    List<EventSummaryDTO> getActiveEvents();

    EventDetailsDTO getEventDetails(int eventId);

    List<UserSummaryDTO> getAllUsers();

    UserDetailsDTO getUserDetails(String userName);

    UserEventInvolvementDTO getUserEventInvolvement(String userName, int eventId);

    /**
     * Returns the existing account whose name matches after trim and case-folding, or
     * creates a new one with a cash balance of zero. The first spelling is kept as the
     * display name. Does not record a login or an online flag.
     */
    UserSummaryDTO registerOrGetUser(String name);

    /**
     * Credits a positive amount of cents. Allowed for a blocked user; does not clear the
     * blocked flag. Trade commands continue to reject a blocked user.
     */
    UserDetailsDTO deposit(String userName, long amountCents);

    /**
     * Parses and validates an EX3 events document in memory. Does not change system state
     * and does not keep the {@code byte[]}.
     */
    PreparedEventImportDTO prepareEventImport(byte[] xml);

    /**
     * Appends previously prepared events. The uploader becomes market maker of each new
     * event. Either every event is added or none are; a failure does not consume ids.
     */
    UploadResultDTO commitEventImport(PreparedEventImportDTO prepared, String uploaderName);

    OpenResultDTO openEvent(String userName, int eventId);

    CloseResultDTO closeEvent(String userName, int eventId, int winningOptionNumber);

    PurchaseResultDTO buyLmsrShares(String userName, int eventId, int optionNumber, long quantity);

    OrderResultDTO placeOrder(String userName,
                              int eventId,
                              int optionNumber,
                              SideDTO side,
                              long quantity,
                              long priceCents);

    OrderResultDTO cancelOrder(String userName, int eventId, long orderId);

    EventSummaryDTO createEvent(CreateEventRequest request);

    StateFileResultDTO saveSystemState(String pathWithoutExtension);

    StateFileResultDTO loadSystemState(String pathWithoutExtension);
}