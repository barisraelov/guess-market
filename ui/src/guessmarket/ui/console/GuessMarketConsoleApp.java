package guessmarket.ui.console;

import guessmarket.engine.api.GuessMarketEngine;
import guessmarket.engine.exception.GuessMarketException;
import guessmarket.engine.impl.GuessMarketEngineImpl;
import guessmarket.ui.console.command.CloseEventCommand;
import guessmarket.ui.console.command.LoadSystemDetailsCommand;
import guessmarket.ui.console.command.LoadSystemStateCommand;
import guessmarket.ui.console.command.ParticipateInEventCommand;
import guessmarket.ui.console.command.SaveSystemStateCommand;
import guessmarket.ui.console.command.ShowEventStatusCommand;
import guessmarket.ui.console.command.ShowEventsCommand;

import java.util.EnumMap;
import java.util.Map;
import java.util.Scanner;

/**
 * The console front end of Guess Market, and the entry point of the application.
 *
 * <p>This is the only class that names a concrete engine. Everything else in this module
 * works through the {@link GuessMarketEngine} interface, so swapping the engine - or
 * putting a completely different front end in front of the same one - costs one line.</p>
 */
public class GuessMarketConsoleApp {

    private final ConsoleWriter writer;
    private final ConsoleReader reader;
    private final Map<MenuOption, MenuCommand> commands;

    public GuessMarketConsoleApp(GuessMarketEngine engine) {
        this.writer = new ConsoleWriter(System.out);
        this.reader = new ConsoleReader(new Scanner(System.in), writer);
        this.commands = buildCommands(engine);
    }

    public static void main(String[] args) {
        new GuessMarketConsoleApp(new GuessMarketEngineImpl()).run();
    }

    public void run() {
        printWelcome();
        boolean running = true;
        while (running) {
            try {
                running = handleOneCommand();
            } catch (InputClosedException e) {
                writer.blankLine();
                writer.notice("Input ended, so the application is shutting down.");
                running = false;
            }
        }
        writer.line("Thank you for using Guess Market. Goodbye!");
    }

    /**
     * Shows the menu, runs whatever the user picked and reports any failure.
     *
     * @return whether the application should keep running
     */
    private boolean handleOneCommand() {
        printMenu();
        MenuOption chosen = MenuOption.byNumber(
                reader.readIntInRange("Your choice (1-" + MenuOption.count() + "): ", 1, MenuOption.count()));

        if (chosen == MenuOption.EXIT) {
            writer.blankLine();
            return false;
        }

        try {
            commands.get(chosen).execute();
        } catch (GuessMarketException e) {
            // Everything the engine refuses to do arrives here, already explained in
            // terms the user can act on, so the session simply carries on.
            writer.blankLine();
            writer.error(e.getMessage());
        } catch (InputClosedException e) {
            throw e;
        } catch (RuntimeException e) {
            writer.blankLine();
            writer.error("Something unexpected went wrong while running \"" + chosen.getLabel()
                    + "\": " + describe(e) + ". The system is still running - please try again.");
        }
        return true;
    }

    private Map<MenuOption, MenuCommand> buildCommands(GuessMarketEngine engine) {
        EventPresenter presenter = new EventPresenter(writer);
        CommandContext context = new CommandContext(engine, reader, writer, presenter);

        Map<MenuOption, MenuCommand> byOption = new EnumMap<>(MenuOption.class);
        byOption.put(MenuOption.LOAD_SYSTEM_DETAILS, new LoadSystemDetailsCommand(context));
        byOption.put(MenuOption.SHOW_EVENTS, new ShowEventsCommand(context));
        byOption.put(MenuOption.SHOW_EVENT_STATUS, new ShowEventStatusCommand(context));
        byOption.put(MenuOption.PARTICIPATE_IN_EVENT, new ParticipateInEventCommand(context));
        byOption.put(MenuOption.CLOSE_EVENT, new CloseEventCommand(context));
        byOption.put(MenuOption.SAVE_SYSTEM_STATE, new SaveSystemStateCommand(context));
        byOption.put(MenuOption.LOAD_SYSTEM_STATE, new LoadSystemStateCommand(context));
        return byOption;
    }

    private void printWelcome() {
        writer.line("===========================================");
        writer.line("            Welcome to Guess Market         ");
        writer.line("===========================================");
        writer.line("Start with command 1 to load a system details file.");
    }

    private void printMenu() {
        writer.heading("Main menu");
        for (MenuOption option : MenuOption.values()) {
            writer.line("  " + option.getNumber() + ". " + option.getLabel());
        }
    }

    private String describe(RuntimeException e) {
        String message = e.getMessage();
        return message == null || message.isEmpty() ? e.getClass().getSimpleName() : message;
    }
}
