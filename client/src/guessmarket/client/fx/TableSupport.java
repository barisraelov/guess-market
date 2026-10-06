package guessmarket.client.fx;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;

/**
 * Narrow tables keep useful column widths and expose the full text through tooltips
 * and horizontal scrolling instead of squeezing labels until they clip.
 */
public final class TableSupport {

    private TableSupport() {
    }

    public static void allowHorizontalScroll(TableView<?> table) {
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        table.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin != null) {
                Platform.runLater(() -> attachHeaderTooltips(table));
            }
        });
        if (table.getSkin() != null) {
            attachHeaderTooltips(table);
        }
    }

    public static <S> void accessibleTextColumn(TableColumn<S, String> column, double minWidth) {
        column.setMinWidth(minWidth);
        if (column.getPrefWidth() < minWidth) {
            column.setPrefWidth(minWidth);
        }
        column.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setTooltip(null);
                    return;
                }
                setText(item);
                setTooltip(new Tooltip(item));
            }
        });
    }

    public static void attachHeaderTooltips(TableView<?> table) {
        if (table == null) {
            return;
        }
        table.applyCss();
        table.layout();
        for (Node header : table.lookupAll(".column-header")) {
            for (Node child : header.lookupAll(".label")) {
                if (child instanceof Label label) {
                    String text = label.getText();
                    if (text != null && !text.isBlank()) {
                        Tooltip existing = label.getTooltip();
                        if (existing == null || !text.equals(existing.getText())) {
                            label.setTooltip(new Tooltip(text));
                        }
                    }
                }
            }
        }
    }
}
