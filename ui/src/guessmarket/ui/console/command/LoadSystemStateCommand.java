package guessmarket.ui.console.command;

import guessmarket.dto.StateFileResultDTO;
import guessmarket.ui.console.CommandContext;
import guessmarket.ui.console.MenuCommandBase;

/**
 * Command 7 (bonus): restores a system saved earlier by command 6, replacing whatever is
 * loaded at the moment.
 *
 * <p>Like loading an XML file, a failed restore leaves the running system untouched.</p>
 */
public class LoadSystemStateCommand extends MenuCommandBase {

    public LoadSystemStateCommand(CommandContext context) {
        super(context);
    }

    @Override
    public void execute() {
        writer().heading("Load saved system state (bonus)");
        writer().line("Please enter the same path and file name you saved with, without an extension.");
        if (engine().isSystemLoaded()) {
            writer().notice("A system is already loaded; restoring will replace it.");
        }

        String path = reader().readNonEmptyLine("Path and file name: ",
                "A path is required. Please type the full path and file name, without an extension.");

        StateFileResultDTO result = engine().loadSystemState(path);

        writer().blankLine();
        writer().line("The saved system state was restored successfully.");
        writer().line("  Restored from   : " + result.getFullFilePath());
        writer().line("  Events in state : " + result.getEventsInState());
    }
}
