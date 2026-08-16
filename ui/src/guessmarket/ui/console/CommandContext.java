package guessmarket.ui.console;

import guessmarket.engine.api.GuessMarketEngine;

/**
 * The shared tools every menu command works with: the engine it drives, and the pieces
 * that talk to the screen and the keyboard.
 *
 * <p>Bundling them means a command is constructed with a single argument, and it also
 * keeps the engine reference in one place.</p>
 */
public class CommandContext {

    private final GuessMarketEngine engine;
    private final ConsoleReader reader;
    private final ConsoleWriter writer;
    private final EventPresenter presenter;

    public CommandContext(GuessMarketEngine engine,
                          ConsoleReader reader,
                          ConsoleWriter writer,
                          EventPresenter presenter) {
        this.engine = engine;
        this.reader = reader;
        this.writer = writer;
        this.presenter = presenter;
    }

    public GuessMarketEngine getEngine() {
        return engine;
    }

    public ConsoleReader getReader() {
        return reader;
    }

    public ConsoleWriter getWriter() {
        return writer;
    }

    public EventPresenter getPresenter() {
        return presenter;
    }
}
