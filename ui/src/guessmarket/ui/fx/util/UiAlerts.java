package guessmarket.ui.fx.util;

import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.stage.Window;

/**
 * Standard information and error dialogs for the JavaFX shell.
 */
public final class UiAlerts {

    private UiAlerts() {
    }

    public static void info(Window owner, String title, String message) {
        show(owner, Alert.AlertType.INFORMATION, title, message);
    }

    public static void error(Window owner, String message) {
        show(owner, Alert.AlertType.ERROR, "Guess Market", message);
    }

    private static void show(Window owner, Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.initOwner(owner);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        if (message != null && message.length() > 180) {
            TextArea area = new TextArea(message);
            area.setEditable(false);
            area.setWrapText(true);
            area.setPrefRowCount(8);
            alert.getDialogPane().setContent(area);
        }
        alert.showAndWait();
    }
}
