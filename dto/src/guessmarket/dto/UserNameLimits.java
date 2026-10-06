package guessmarket.dto;

/**
 * Shared user-name validation. The same limit is used by the server, the engine,
 * the client and tests. The server remains authoritative.
 */
public final class UserNameLimits {

    public static final int MAX_CODE_POINTS = 100;
    public static final String EMPTY =
            "A user name is required after trimming leading and trailing blanks.";
    public static final String TOO_LONG =
            "A user name must be at most 100 characters.";

    private UserNameLimits() {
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
