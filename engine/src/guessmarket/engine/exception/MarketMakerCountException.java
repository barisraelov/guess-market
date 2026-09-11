package guessmarket.engine.exception;

import java.util.List;

/**
 * Raised when an event does not have exactly one market maker.
 *
 * <p>Every event needs one, because only the market maker may open it, close it and collect
 * its commission; and it cannot have two, because they would both be entitled to do so.</p>
 */
public class MarketMakerCountException extends XmlContentException {

    private static final long serialVersionUID = 1L;

    public MarketMakerCountException(String filePath, int eventId, String eventName, List<String> marketMakerNames) {
        super(filePath, buildMessage(filePath, eventId, eventName, marketMakerNames));
    }

    private static String buildMessage(String filePath, int eventId, String eventName, List<String> names) {
        String detail = names.isEmpty()
                ? "no user is listed as its market maker"
                : "it has " + names.size() + " market makers (" + String.join(", ", names) + ")";
        return "The file \"" + filePath + "\" cannot be used: event " + eventId + " (\"" + eventName
                + "\") cannot be loaded because " + detail + ".";
    }
}
