package guessmarket.engine.loader;

import guessmarket.engine.generated.GMEvent;

import java.util.List;

/**
 * Reads raw values out of the generated binding classes and normalises them.
 *
 * <p>Blanks around a value are meaningless in this file format and are always removed.</p>
 */
final class XmlFieldReader {

    private XmlFieldReader() {
    }

    /**
     * The event name as a single string.
     *
     * <p>The supplied schema types the {@code name} attribute as {@code xs:list}, so the
     * binding hands it over already split on whitespace. Re-joining the pieces with a
     * single blank rebuilds the name and trims it at the same time, which is exactly the
     * behaviour the exercise asks for.</p>
     */
    static String eventName(GMEvent event) {
        List<String> nameParts = event.getName();
        if (nameParts == null || nameParts.isEmpty()) {
            return "";
        }
        return String.join(" ", nameParts).trim();
    }

    static String trimmed(String value) {
        return value == null ? "" : value.trim();
    }

    /** A name to fall back on in error messages when the real one is missing. */
    static String nameForMessages(GMEvent event) {
        String name = eventName(event);
        return name.isEmpty() ? "<unnamed>" : name;
    }
}
