package guessmarket.engine.loader;

import guessmarket.engine.model.GuessMarketSystem;

/**
 * Turns an external system details file into a ready-to-use system.
 *
 * <p>Reading the file, checking it and converting it are all logic, so they live here in
 * the engine rather than in whichever user interface happened to collect the path.</p>
 */
public interface SystemDataLoader {

    /**
     * Reads and fully validates the file at the given path.
     *
     * <p>Implementations must either return a complete, valid system or throw; they must
     * never return a partially built result, so that a caller can safely keep its previous
     * state when a load fails.</p>
     *
     * @param filePath full path to the file, as typed by the user
     * @return the system described by the file
     * @throws guessmarket.engine.exception.FileLoadException if the file cannot be used
     */
    GuessMarketSystem load(String filePath);
}
