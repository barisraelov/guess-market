package guessmarket.client.fx;

/**
 * Parses trade quantities and dollar prices to cents using only decimal digits.
 * Never converts money through {@code double}.
 */
public final class MoneyInput {

    private MoneyInput() {
    }

    public static Long parsePositiveQuantity(String raw) {
        if (raw == null) {
            return null;
        }
        String text = raw.trim();
        if (text.isEmpty() || !text.matches("[1-9][0-9]*")) {
            return null;
        }
        try {
            long value = Long.parseLong(text);
            return value > 0L ? value : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * Accepts a positive dollar amount with optional cents, up to two fraction digits
     * ({@code 10}, {@code 10.5}, {@code 10.50}). Returns cents, or {@code null} if invalid.
     */
    public static Long parseDollarsToCents(String raw) {
        if (raw == null) {
            return null;
        }
        String text = raw.trim();
        if (text.isEmpty() || !text.matches("[0-9]+(\\.[0-9]{1,2})?")) {
            return null;
        }
        int dot = text.indexOf('.');
        String whole = dot < 0 ? text : text.substring(0, dot);
        String fraction = dot < 0 ? "" : text.substring(dot + 1);
        long dollars;
        try {
            dollars = Long.parseLong(whole);
        } catch (NumberFormatException ex) {
            return null;
        }
        int centsPart = 0;
        if (fraction.length() == 1) {
            centsPart = (fraction.charAt(0) - '0') * 10;
        } else if (fraction.length() == 2) {
            centsPart = (fraction.charAt(0) - '0') * 10 + (fraction.charAt(1) - '0');
        }
        try {
            long cents = Math.addExact(Math.multiplyExact(dollars, 100L), centsPart);
            return cents > 0L ? cents : null;
        } catch (ArithmeticException ex) {
            return null;
        }
    }
}
