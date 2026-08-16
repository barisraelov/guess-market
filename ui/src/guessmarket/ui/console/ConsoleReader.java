package guessmarket.ui.console;

import java.util.Scanner;

/**
 * Collects input from the user.
 *
 * <p>Gathering valid input is the user interface's own job, so every prompt here keeps
 * asking until it gets something usable instead of letting bad input reach the engine.
 * That does not excuse the engine from checking as well - it never trusts this layer -
 * but it does spare the user a stack trace for a simple typo.</p>
 */
public class ConsoleReader {

    private final Scanner scanner;
    private final ConsoleWriter writer;

    public ConsoleReader(Scanner scanner, ConsoleWriter writer) {
        this.scanner = scanner;
        this.writer = writer;
    }

    /**
     * Reads one line exactly as typed, apart from surrounding blanks.
     *
     * @throws InputClosedException when there is no more input to read
     */
    public String readLine(String prompt) {
        writer.prompt(prompt);
        if (!scanner.hasNextLine()) {
            throw new InputClosedException();
        }
        return scanner.nextLine().trim();
    }

    /**
     * Reads a line and keeps asking while it is blank.
     */
    public String readNonEmptyLine(String prompt, String emptyMessage) {
        while (true) {
            String line = readLine(prompt);
            if (!line.isEmpty()) {
                return line;
            }
            writer.error(emptyMessage);
        }
    }

    /**
     * Reads a whole number within the given inclusive range, re-prompting until it gets one.
     */
    public int readIntInRange(String prompt, int minimum, int maximum) {
        while (true) {
            String line = readLine(prompt);
            Integer value = parseInt(line);
            if (value == null) {
                writer.error("\"" + line + "\" is not a whole number. Please enter a number between "
                        + minimum + " and " + maximum + ".");
            } else if (value < minimum || value > maximum) {
                writer.error(value + " is out of range. Please enter a number between "
                        + minimum + " and " + maximum + ".");
            } else {
                return value;
            }
        }
    }

    /**
     * Reads a strictly positive whole number, re-prompting until it gets one.
     */
    public long readPositiveLong(String prompt) {
        while (true) {
            String line = readLine(prompt);
            Long value = parseLong(line);
            if (value == null) {
                writer.error("\"" + line + "\" is not a whole number. Please enter a positive amount.");
            } else if (value <= 0L) {
                writer.error("The amount must be greater than zero. Please enter a positive amount.");
            } else {
                return value;
            }
        }
    }

    private Integer parseInt(String text) {
        try {
            return Integer.valueOf(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Long parseLong(String text) {
        try {
            return Long.valueOf(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
