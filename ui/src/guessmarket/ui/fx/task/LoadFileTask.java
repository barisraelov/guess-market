package guessmarket.ui.fx.task;

import guessmarket.dto.LoadResultDTO;
import guessmarket.engine.api.GuessMarketEngine;
import javafx.concurrent.Task;

/**
 * Loads a system-details XML file on a background thread.
 *
 * <p>The artificial pause is required by the exercise so that the progress bar is actually
 * visible. The engine itself is only called after that pause; a failed load therefore
 * cannot replace a previously loaded system.</p>
 */
public final class LoadFileTask extends Task<LoadResultDTO> {

    private static final long DELAY_MS = 1_500L;
    private static final int STEPS = 15;

    private final GuessMarketEngine engine;
    private final String filePath;

    public LoadFileTask(GuessMarketEngine engine, String filePath) {
        this.engine = engine;
        this.filePath = filePath;
    }

    @Override
    protected LoadResultDTO call() throws Exception {
        updateMessage("Reading " + filePath + " ...");
        long slice = DELAY_MS / STEPS;
        for (int i = 1; i <= STEPS; i++) {
            if (isCancelled()) {
                updateMessage("Cancelled");
                return null;
            }
            Thread.sleep(slice);
            updateProgress(i, STEPS + 1);
        }
        updateMessage("Validating and loading events ...");
        LoadResultDTO loaded = engine.loadSystemDetails(filePath);
        updateProgress(STEPS + 1, STEPS + 1);
        updateMessage("Loaded " + loaded.getEventsLoaded() + " events, "
                + loaded.getUsersLoaded() + " users");
        return loaded;
    }
}
