package guessmarket.ui.console.command;

import guessmarket.dto.CloseResultDTO;
import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.EventSummaryDTO;
import guessmarket.ui.console.CommandContext;
import guessmarket.ui.console.MenuCommandBase;

import java.util.List;

/**
 * Command 5: decides an event and settles it.
 *
 * <p>Only events that are still open are offered, since an event can be decided exactly
 * once.</p>
 */
public class CloseEventCommand extends MenuCommandBase {

    public CloseEventCommand(CommandContext context) {
        super(context);
    }

    @Override
    public void execute() {
        List<EventSummaryDTO> activeEvents = engine().getActiveEvents();

        writer().heading("Close an event");
        int eventId = chooseEvent(activeEvents, "Which event would you like to close?");

        // The exercise asks for the full command 3 view here, not just the state section,
        // so the user sees exactly what they are about to decide.
        EventDetailsDTO before = engine().getEventDetails(eventId);
        presenter().printEventDetails(before);
        writer().blankLine();

        int optionCount = before.getOptionStates().size();
        int winningOptionNumber = reader().readIntInRange(
                "Which option turned out to be the winning one? (1-" + optionCount + "): ", 1, optionCount);

        CloseResultDTO result = engine().closeEvent(eventId, winningOptionNumber);

        printSettlement(result);
        presenter().printEventDetails(result.getEventAfterClose());
    }

    private void printSettlement(CloseResultDTO result) {
        writer().blankLine();
        writer().line("The event is now closed. The winning option is \""
                + result.getWinningOptionName() + "\".");
        writer().line("  Winning shares held : " + result.getWinningShares());
        writer().line("  Payout before fees  : " + money(result.getGrossPayout()));
        writer().line("  Closing commission  : " + money(result.getClosingCommission()));
        writer().line("  Paid to the winners : " + money(result.getNetPaidToWinners()));
    }
}
