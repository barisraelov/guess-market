package guessmarket.client.fx;

import java.util.Locale;

/**
 * Screen formatting: money always has two decimal places and a dot as the separator.
 * Missing values and {@link Double#NaN} are shown as {@code N/A}, never as {@code 0}.
 */
public final class Formats {

    private static final Locale DISPLAY_LOCALE = Locale.US;

    private Formats() {
    }

    public static String money(double amount) {
        return String.format(DISPLAY_LOCALE, "%.2f", removeNegativeZero(amount));
    }

    public static String moneyCents(long cents) {
        return "$" + money(cents / 100.0);
    }

    public static String priceCents(Long cents) {
        return cents == null ? "N/A" : moneyCents(cents);
    }

    public static String value(double optionValue) {
        if (Double.isNaN(optionValue)) {
            return "N/A";
        }
        return String.format(DISPLAY_LOCALE, "%.2f", removeNegativeZero(optionValue));
    }

    public static String signedMoneyCents(long cents) {
        double cleaned = removeNegativeZero(cents / 100.0);
        String formatted = String.format(DISPLAY_LOCALE, "%.2f", Math.abs(cleaned));
        return (cleaned < 0 ? "-$" : "+$") + formatted;
    }

    public static String holdingValue(Long cents) {
        return cents == null ? "N/A" : moneyCents(cents);
    }

    private static double removeNegativeZero(double amount) {
        return Math.abs(amount) < 0.005 ? 0.0 : amount;
    }
}
