package guessmarket.engine.model;

import java.util.Locale;

/**
 * How user names are compared.
 *
 * <p>The exercise sets two rules for text coming out of the file, and both apply to user
 * names. Blanks around a value are meaningless, so they are trimmed; and English input is
 * compared without regard to capitalisation, so {@code MoMo} and {@code mOmO} are the same
 * name. Two users whose names differ only by those two things are therefore a duplicate,
 * and looking a user up works whichever way the caller happens to type the name.</p>
 *
 * <p>Only the comparison is normalised. Every user keeps, and is displayed with, the exact
 * spelling that appeared in the file.</p>
 */
public final class Names {

    private Names() {
    }

    /** The comparison key for a name: trimmed and case-folded. */
    public static String key(String rawName) {
        if (rawName == null) {
            return "";
        }
        return rawName.strip().toLowerCase(Locale.ROOT);
    }

    /** The display form of a name: stripped, but otherwise exactly as written. */
    public static String display(String rawName) {
        return rawName == null ? "" : rawName.strip();
    }
}
