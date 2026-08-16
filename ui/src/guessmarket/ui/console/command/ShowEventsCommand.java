package guessmarket.ui.console.command;

import guessmarket.dto.EventSummaryDTO;
import guessmarket.ui.console.CommandContext;
import guessmarket.ui.console.MenuCommandBase;

import java.util.List;

/**
 * Command 2: lists every event currently loaded, with all of its descriptive details.
 */
public class ShowEventsCommand extends MenuCommandBase {

    public ShowEventsCommand(CommandContext context) {
        super(context);
    }

    @Override
    public void execute() {
        List<EventSummaryDTO> events = engine().getAllEvents();

        writer().heading("Events currently loaded (" + events.size() + ")");
        presenter().printEventList(events);
    }
}
