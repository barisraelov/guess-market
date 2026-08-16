package guessmarket.ui.console;

/**
 * The commands offered by the main menu, in the order they are shown.
 *
 * <p>Keeping them in an enum means the menu text, the numbers the user types and the set
 * of things the application can actually do can never drift apart.</p>
 */
public enum MenuOption {

    LOAD_SYSTEM_DETAILS("Load system details file"),
    SHOW_EVENTS("Show events"),
    SHOW_EVENT_STATUS("Show event trading status"),
    PARTICIPATE_IN_EVENT("Participate in an event"),
    CLOSE_EVENT("Close an event"),
    SAVE_SYSTEM_STATE("Save system state to a file (bonus)"),
    LOAD_SYSTEM_STATE("Load system state from a file (bonus)"),
    EXIT("Exit");

    private final String label;

    MenuOption(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** The number the user types in order to pick this command. */
    public int getNumber() {
        return ordinal() + 1;
    }

    public static MenuOption byNumber(int number) {
        return values()[number - 1];
    }

    public static int count() {
        return values().length;
    }
}
