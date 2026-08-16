package guessmarket.ui.console.command;

import guessmarket.dto.LoadResultDTO;
import guessmarket.engine.api.GuessMarketEngine;
import guessmarket.ui.console.CommandContext;
import guessmarket.ui.console.MenuCommandBase;

/**
 * Command 1: takes a path from the user and hands it to the engine.
 *
 * <p>Note how little happens here. Checking the file, parsing it and validating it are all
 * logic and therefore belong to the engine; this class only collects the path.</p>
 */
public class LoadSystemDetailsCommand extends MenuCommandBase {

    public LoadSystemDetailsCommand(CommandContext context) {
        super(context);
    }

    @Override
    public void execute() {
        GuessMarketEngine engine = engine();
        writer().heading("Load system details file");
        writer().line("Please enter the full path of the XML file you would like to load.");
        writer().line("The path may contain spaces, and does not need to be quoted.");

        String path = reader().readNonEmptyLine("Full file path: ",
                "A file path is required. Please type the full path to your .xml file.");

        LoadResultDTO result = engine.loadSystemDetails(path);

        writer().blankLine();
        writer().line("The file was found valid and was loaded in full.");
        writer().line("  File           : " + result.getFilePath());
        writer().line("  Events loaded  : " + result.getEventsLoaded());
        writer().line("  Subsidy funded : " + money(result.getTotalSubsidyInvested())
                + " placed into the event accounts by the market maker.");
    }
}
