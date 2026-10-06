package guessmarket.engine.importing;

import guessmarket.engine.exception.EventImportException;

/**
 * Converts {@code allow-mint} without {@link Boolean#parseBoolean(String)}, which would
 * silently map unrecognised text to {@code false}.
 */
public final class AllowMint {

    private AllowMint() {
    }

    public static boolean parse(String raw) {
        String value = raw == null ? "" : raw.trim();
        if ("true".equals(value)) {
            return true;
        }
        if ("false".equals(value)) {
            return false;
        }
        throw new EventImportException(
                "allow-mint must be exactly \"true\" or \"false\" after trimming, not \"" + value + "\".");
    }
}
