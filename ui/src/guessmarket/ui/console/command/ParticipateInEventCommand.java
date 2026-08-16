package guessmarket.ui.console.command;

import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.EventSummaryDTO;
import guessmarket.dto.PurchaseRequestDTO;
import guessmarket.dto.PurchaseResultDTO;
import guessmarket.ui.console.CommandContext;
import guessmarket.ui.console.MenuCommandBase;

import java.util.List;

/**
 * Command 4: buys shares in an event.
 *
 * <p>The user is walked through it: only events still open for trading are offered, the
 * current state is shown before anything is chosen, and the payment is broken down
 * afterwards next to the state the purchase left behind.</p>
 */
public class ParticipateInEventCommand extends MenuCommandBase {

    public ParticipateInEventCommand(CommandContext context) {
        super(context);
    }

    @Override
    public void execute() {
        List<EventSummaryDTO> activeEvents = engine().getActiveEvents();

        writer().heading("Participate in an event");
        int eventId = chooseEvent(activeEvents, "Which event would you like to trade in?");

        EventDetailsDTO before = engine().getEventDetails(eventId);
        writer().blankLine();
        presenter().printCurrentState(before);
        writer().blankLine();

        int optionCount = before.getOptionStates().size();
        int optionNumber = reader().readIntInRange(
                "Which option would you like to buy? (1-" + optionCount + "): ", 1, optionCount);
        long quantity = reader().readPositiveLong("How many shares would you like to buy? ");

        PurchaseResultDTO result = engine().participateInEvent(
                new PurchaseRequestDTO(eventId, optionNumber, quantity));

        printReceipt(result);
        writer().blankLine();
        presenter().printCurrentState(result.getEventAfterPurchase());
        writer().line("Event account balance after the purchase: "
                + money(result.getEventAfterPurchase().getAccountBalance()));
    }

    private void printReceipt(PurchaseResultDTO result) {
        writer().blankLine();
        writer().line("Purchase completed: " + result.getQuantity()
                + " share(s) of \"" + result.getOptionName() + "\".");
        writer().line("  Price of the shares : " + money(result.getSharesCost()));
        writer().line("  Commission          : " + money(result.getCommissionPaid()));
        writer().line("  Total paid          : " + money(result.getTotalPaid()));
    }
}
