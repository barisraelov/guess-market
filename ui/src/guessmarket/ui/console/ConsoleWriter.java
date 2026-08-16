package guessmarket.ui.console;

import java.io.PrintStream;

/**
 * The single place in the whole system that writes to the screen.
 *
 * <p>Output is plain text only: no colours and no screen clearing, both of which the
 * exercise rules out.</p>
 */
public class ConsoleWriter {

    private final PrintStream out;

    public ConsoleWriter(PrintStream out) {
        this.out = out;
    }

    public void line(String text) {
        out.println(text);
    }

    public void blankLine() {
        out.println();
    }

    /** A prompt, deliberately left without a line break so the user types beside it. */
    public void prompt(String text) {
        out.print(text);
        out.flush();
    }

    public void error(String message) {
        out.println("[Error] " + message);
    }

    public void notice(String message) {
        out.println("[Note] " + message);
    }

    public void heading(String title) {
        out.println();
        out.println(title);
        out.println(repeat('-', title.length()));
    }

    private static String repeat(char character, int times) {
        StringBuilder builder = new StringBuilder(times);
        for (int i = 0; i < times; i++) {
            builder.append(character);
        }
        return builder.toString();
    }
}
