package guessmarket.ui.console.command;

import guessmarket.dto.StateFileResultDTO;
import guessmarket.ui.console.CommandContext;
import guessmarket.ui.console.MenuCommandBase;

/**
 * Command 6 (bonus): writes the whole system - events, balances and trade history - to a
 * file so a later run can pick up exactly where this one left off.
 */
public class SaveSystemStateCommand extends MenuCommandBase {

    public SaveSystemStateCommand(CommandContext context) {
        super(context);
    }

    @Override
    public void execute() {
        writer().heading("Save system state (bonus)");
        writer().line("Please enter a full path and file name, without an extension.");
        writer().line("The system adds its own extension, so the same name can be reused when loading.");

        String path = reader().readNonEmptyLine("Path and file name: ",
                "A path is required. Please type the full path and file name, without an extension.");

        StateFileResultDTO result = engine().saveSystemState(path);

        writer().blankLine();
        writer().line("The current system state was saved successfully.");
        writer().line("  Saved to        : " + result.getFullFilePath());
        writer().line("  Events in state : " + result.getEventsInState());
    }
}
