package guessmarket.engine.loader;

import guessmarket.engine.model.GuessEvent;

import java.util.List;

/**
 * Turns an external system details file into a ready-to-use set of events.
 *
 * <p>Reading the file, checking it and converting it are all logic, so they live here in
 * the engine rather than in whichever user interface happened to collect the path.</p>
 */
public interface SystemDataLoader {

    /**
     * Reads and fully validates the file at the given path.
     *
     * <p>Implementations must either return a complete, valid set of events or throw; they
     * must never return a partially built result, so that a caller can safely keep its
     * previous state when a load fails.</p>
     *
     * @param filePath full path to the file, as typed by the user
     * @return the events described by the file, in the order they appear in it
     * @throws guessmarket.engine.exception.FileLoadException if the file cannot be used
     */
    List<GuessEvent> load(String filePath);
}
