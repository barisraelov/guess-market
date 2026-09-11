package guessmarket.ui.fx.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Screen formatting: money always has two decimal places and a dot as the separator.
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

    public static long dollarsToCents(String text) {
        BigDecimal amount = new BigDecimal(text.trim());
        return amount.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    private static double removeNegativeZero(double amount) {
        return Math.abs(amount) < 0.005 ? 0.0 : amount;
    }
}
