package guessmarket.engine.api;

import guessmarket.dto.CloseResultDTO;
import guessmarket.dto.CreateEventRequest;
import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.EventSummaryDTO;
import guessmarket.dto.LoadResultDTO;
import guessmarket.dto.OpenResultDTO;
import guessmarket.dto.OrderResultDTO;
import guessmarket.dto.PurchaseResultDTO;
import guessmarket.dto.StateFileResultDTO;
import guessmarket.dto.UserDetailsDTO;
import guessmarket.dto.UserEventInvolvementDTO;
import guessmarket.dto.UserSummaryDTO;
import guessmarket.dto.SideDTO;

import java.util.List;

/**
 * Everything a user interface is allowed to ask of the Guess Market system.
 *
 * <p>The engine is passive: it reacts to requests, answers exclusively in data transfer
 * objects, and never exposes its own objects. Problems are reported by throwing subclasses
 * of {@link guessmarket.engine.exception.GuessMarketException}.</p>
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
