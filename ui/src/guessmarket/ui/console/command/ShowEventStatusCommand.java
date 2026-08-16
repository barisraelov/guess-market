package guessmarket.ui.console.command;

import guessmarket.dto.EventSummaryDTO;
import guessmarket.ui.console.CommandContext;
import guessmarket.ui.console.MenuCommandBase;

import java.util.List;

/**
 * Command 3: lets the user pick any event - open or already decided - and shows its full
 * trading state.
 */
public class ShowEventStatusCommand extends MenuCommandBase {

    public ShowEventStatusCommand(CommandContext context) {
        super(context);
    }

    @Override
    public void execute() {
        List<EventSummaryDTO> events = engine().getAllEvents();

        writer().heading("Show event trading status");
        int eventId = chooseEvent(events, "Which event would you like to inspect?");

        presenter().printEventDetails(engine().getEventDetails(eventId));
    }
}
