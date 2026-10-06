package guessmarket.dto;

/**
 * Shared Chat validation. The same limit is used by the server, the client and tests.
 */
public final class ChatLimits {

    public static final int MAX_CODE_POINTS = 500;
    public static final int MAX_CHAT_MESSAGES = 10_000;
    public static final int MAX_CHAT_DELTA_MESSAGES = 500;
    public static final String EMPTY_MESSAGE = "Chat message text is required.";
    public static final String TOO_LONG =
            "Chat message text must be at most 500 characters.";

    private ChatLimits() {
    }

    public static String stripped(String raw) {
        return raw == null ? "" : raw.strip();
    }

    public static int codePointCount(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        return text.codePointCount(0, text.length());
    }

    public static boolean tooLong(String stripped) {
        return codePointCount(stripped) > MAX_CODE_POINTS;
    }
}
