package guessmarket.ui.console;

import java.util.Locale;

/**
 * Number formatting for the screen.
 *
 * <p>Everything is shown with two decimal places, and always with a dot as the decimal
 * separator: the formatting is pinned to a fixed locale so the display does not change
 * with the regional settings of the machine it runs on.</p>
 */
public final class Formats {

    private static final Locale DISPLAY_LOCALE = Locale.US;

    private Formats() {
    }

    /** An amount of money, for example {@code 69.31}. */
    public static String money(double amount) {
        return String.format(DISPLAY_LOCALE, "%.2f", removeNegativeZero(amount));
    }

    /** An option value in the range 0..1, for example {@code 0.73}. */
    public static String value(double optionValue) {
        return String.format(DISPLAY_LOCALE, "%.2f", removeNegativeZero(optionValue));
    }

    /** A signed amount, so a profit and a loss can be told apart at a glance. */
    public static String signedMoney(double amount) {
        double cleaned = removeNegativeZero(amount);
        String formatted = String.format(DISPLAY_LOCALE, "%.2f", Math.abs(cleaned));
        return (cleaned < 0 ? "-" : "+") + formatted;
    }

    /**
     * Rounding can leave a value a hair below zero, which would otherwise print as the
     * confusing "-0.00".
     */
    private static double removeNegativeZero(double amount) {
        return Math.abs(amount) < 0.005 ? 0.0 : amount;
    }

    /** Pads on the right so columns of text line up. */
    public static String padRight(String text, int width) {
        if (text.length() >= width) {
            return text;
        }
        StringBuilder builder = new StringBuilder(text);
        while (builder.length() < width) {
            builder.append(' ');
        }
        return builder.toString();
    }
}
