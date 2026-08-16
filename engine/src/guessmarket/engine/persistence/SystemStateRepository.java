package guessmarket.engine.persistence;

import guessmarket.engine.model.GuessMarketSystem;

/**
 * Stores and retrieves whole system snapshots (bonus feature).
 *
 * <p>Callers deal in a path without an extension; choosing and appending one is the
 * repository's business, so the storage format can change without touching anything else.</p>
 */
public interface SystemStateRepository {

    /**
     * @return the full path the snapshot was actually written to, extension included
     */
    String save(GuessMarketSystem system, String pathWithoutExtension);

    /**
     * @throws guessmarket.engine.exception.StatePersistenceException if it cannot be read back
     */
    GuessMarketSystem load(String pathWithoutExtension);

    /** The full path a given extension-less path maps to. */
    String resolveFullPath(String pathWithoutExtension);
}
