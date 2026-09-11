package guessmarket.engine.loader;

import guessmarket.engine.generated.GMEvent;

/**
 * Reads raw values out of the generated binding classes and normalises them.
 *
 * <p>Blanks around a value are meaningless in this file format and are always removed.</p>
 */
final class XmlFieldReader {

    private XmlFieldReader() {
    }

    static String eventName(GMEvent event) {
        return trimmed(event.getName());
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
