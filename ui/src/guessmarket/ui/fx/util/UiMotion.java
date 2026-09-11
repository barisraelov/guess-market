package guessmarket.ui.fx.util;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.util.Duration;

/**
 * The three bonus animations. They stay off until the header checkbox is selected.
 */
public final class UiMotion {

    private static final Duration FADE = Duration.millis(450);
    private static final Duration SLIDE = Duration.millis(400);
    private static final Duration PULSE = Duration.millis(280);

    private boolean enabled;

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void fadeIn(Node node) {
        if (!enabled || node == null) {
            return;
        }
        FadeTransition fade = new FadeTransition(FADE, node);
        fade.setFromValue(0.25);
        fade.setToValue(1.0);
        fade.play();
    }

    public void slideIn(Node node) {
        if (!enabled || node == null) {
            return;
        }
        TranslateTransition slide = new TranslateTransition(SLIDE, node);
        slide.setFromX(-36);
        slide.setToX(0);
        slide.play();
    }

    public void pulseNewestRow(TableView<?> table) {
        if (!enabled || table == null || table.getItems().isEmpty()) {
            return;
        }
        table.applyCss();
        table.layout();
        for (Node child : table.lookupAll(".table-row-cell")) {
            if (child instanceof TableRow<?> row && !row.isEmpty() && row.getIndex() == 0) {
                ScaleTransition pulse = new ScaleTransition(PULSE, row);
                pulse.setFromX(1.0);
                pulse.setFromY(1.0);
                pulse.setToX(1.04);
                pulse.setToY(1.08);
                pulse.setCycleCount(2);
                pulse.setAutoReverse(true);
                pulse.play();
                return;
            }
        }
    }
}
