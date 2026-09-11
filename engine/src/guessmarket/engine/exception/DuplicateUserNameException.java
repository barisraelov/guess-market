package guessmarket.engine.exception;

/**
 * Raised when two users in the file turn out to be the same person.
 *
 * <p>Names are compared trimmed and without regard to capitalisation, so the two spellings
 * carried by this exception can look different while still being a duplicate. Both are
 * reported so the user can see exactly which pair of lines to go and fix.</p>
 */
public class DuplicateUserNameException extends XmlContentException {

    private static final long serialVersionUID = 1L;

    public DuplicateUserNameException(String filePath, String firstSpelling, String secondSpelling) {
        super(filePath, buildMessage(filePath, firstSpelling, secondSpelling));
    }

    private static String buildMessage(String filePath, String firstSpelling, String secondSpelling) {
        String detail = firstSpelling.equals(secondSpelling)
                ? "the user \"" + firstSpelling + "\" is defined twice"
                : "the users \"" + firstSpelling + "\" and \"" + secondSpelling + "\" are the same name, "
                        + "because names are compared without their surrounding blanks and without "
                        + "regard to capitalisation";
        return "The file \"" + filePath + "\" cannot be used: " + detail + ".";
    }
}
