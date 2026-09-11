package guessmarket.ui.fx;

import guessmarket.engine.api.GuessMarketEngine;
import guessmarket.ui.fx.util.UiMotion;
import javafx.scene.Node;
import javafx.scene.control.TableView;
import javafx.stage.Window;

/**
 * What nested tab controllers need from the main window.
 */
public interface AppHost {

    GuessMarketEngine engine();

    boolean isSystemLoaded();

    Window window();

    void refreshAfterMutation(Integer selectedEventId, String selectedUserName);

    void showError(String message);

    void showInfo(String title, String message);

    UiMotion motion();

    void animateDetails(Node node);

    void animateTrade(TableView<?> table);
}
