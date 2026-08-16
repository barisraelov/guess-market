package guessmarket.ui.console;

/**
 * One action the user can pick from the main menu.
 *
 * <p>Implementations collect whatever extra input they need, call the engine and present
 * the answer. They are free to let engine exceptions escape: the main loop catches them
 * and reports them, so the system keeps running whatever happens.</p>
 */
public interface MenuCommand {

    void execute();
}
