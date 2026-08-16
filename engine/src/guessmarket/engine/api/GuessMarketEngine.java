package guessmarket.engine.api;

import guessmarket.dto.CloseResultDTO;
import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.EventSummaryDTO;
import guessmarket.dto.LoadResultDTO;
import guessmarket.dto.PurchaseRequestDTO;
import guessmarket.dto.PurchaseResultDTO;
import guessmarket.dto.StateFileResultDTO;

import java.util.List;

/**
 * Everything a user interface is allowed to ask of the Guess Market system.
 *
 * <p>This is the only type a UI needs to know about: the concrete engine is named in
 * exactly one place, at application start-up. The engine itself is passive - it has no
 * idea who is calling it - and it answers exclusively in data transfer objects, never in
 * formatted text and never with its own internal objects.</p>
 *
 * <p>Problems are reported by throwing subclasses of
 * {@link guessmarket.engine.exception.GuessMarketException}, each carrying the detail
 * needed to explain to the user what went wrong.</p>
 */
public interface GuessMarketEngine {

    /**
     * Takes in a system details file, replacing whatever was loaded before.
     *
     * <p>If the file turns out to be unusable the previously loaded system is left exactly
     * as it was.</p>
     *
     * @param filePath the full path supplied by the user
     * @throws guessmarket.engine.exception.FileLoadException when the file cannot be used
     */
    LoadResultDTO loadSystemDetails(String filePath);

    /**
     * Whether a valid file has been loaded, so the UI can tell the user up front that a
     * command is not available yet.
     */
    boolean isSystemLoaded();

    /**
     * Every loaded event, in file order.
     *
     * @throws guessmarket.engine.exception.NoFileLoadedException if nothing is loaded
     */
    List<EventSummaryDTO> getAllEvents();

    /**
     * Only the events that are still open for trading, in file order.
     *
     * @throws guessmarket.engine.exception.NoFileLoadedException if nothing is loaded
     * @throws guessmarket.engine.exception.NoActiveEventsException if all events are closed
     */
    List<EventSummaryDTO> getActiveEvents();

    /**
     * The full trading state of a single event.
     *
     * @throws guessmarket.engine.exception.EventNotFoundException if no such event exists
     */
    EventDetailsDTO getEventDetails(int eventId);

    /**
     * Buys shares of one outcome of an event.
     *
     * @throws guessmarket.engine.exception.EventClosedException if the event is decided
     * @throws guessmarket.engine.exception.InvalidQuantityException for a non-positive amount
     * @throws guessmarket.engine.exception.InvalidSelectionException for an unknown option
     */
    PurchaseResultDTO participateInEvent(PurchaseRequestDTO request);

    /**
     * Decides an event in favour of one outcome and settles it.
     *
     * @param winningOptionNumber the 1-based winning option
     * @throws guessmarket.engine.exception.EventClosedException if it is already decided
     */
    CloseResultDTO closeEvent(int eventId, int winningOptionNumber);

    /**
     * Bonus: writes the whole current system, history included, to a file.
     *
     * @param pathWithoutExtension full path and file name, without an extension
     */
    StateFileResultDTO saveSystemState(String pathWithoutExtension);

    /**
     * Bonus: restores a system previously written by {@link #saveSystemState(String)}.
     *
     * <p>As with loading an XML file, a failure leaves the current system untouched.</p>
     *
     * @param pathWithoutExtension full path and file name, without an extension
     */
    StateFileResultDTO loadSystemState(String pathWithoutExtension);
}
