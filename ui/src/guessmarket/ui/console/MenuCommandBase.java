package guessmarket.ui.console;

import guessmarket.dto.EventSummaryDTO;
import guessmarket.engine.api.GuessMarketEngine;

import java.util.List;

/**
 * Shared groundwork for the menu commands: short names for the tools they all use, and
 * the "show a numbered list, then read a choice from it" step that three of them repeat.
 */
public abstract class MenuCommandBase implements MenuCommand {

    private final CommandContext context;

    protected MenuCommandBase(CommandContext context) {
        this.context = context;
    }

    protected GuessMarketEngine engine() {
        return context.getEngine();
    }

    protected ConsoleReader reader() {
        return context.getReader();
    }

    protected ConsoleWriter writer() {
        return context.getWriter();
    }

    protected EventPresenter presenter() {
        return context.getPresenter();
    }

    protected String money(double amount) {
        return Formats.money(amount);
    }

    /**
     * Shows the given events and asks the user to pick one of them by its position in
     * the list.
     *
     * @return the id of the chosen event
     */
    protected int chooseEvent(List<EventSummaryDTO> events, String prompt) {
        presenter().printEventList(events);
        int choice = reader().readIntInRange(prompt + " (1-" + events.size() + "): ", 1, events.size());
        return events.get(choice - 1).getId();
    }
}
