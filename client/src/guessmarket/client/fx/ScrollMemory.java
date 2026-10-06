package guessmarket.client.fx;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.ScrollBar;

/**
 * Remembers a vertical scrollbar position across list refreshes.
 */
public final class ScrollMemory {

    private ScrollMemory() {
    }

    public static double vertical(Node node) {
        ScrollBar bar = bar(node, Orientation.VERTICAL);
        return bar == null ? Double.NaN : bar.getValue();
    }

    public static void restore(Node node, double value) {
        if (Double.isNaN(value)) {
            return;
        }
        ScrollBar bar = bar(node, Orientation.VERTICAL);
        if (bar != null) {
            bar.setValue(value);
        }
    }

    private static ScrollBar bar(Node node, Orientation orientation) {
        if (node == null) {
            return null;
        }
        for (Node child : node.lookupAll(".scroll-bar")) {
            if (child instanceof ScrollBar scrollBar && scrollBar.getOrientation() == orientation) {
                return scrollBar;
            }
        }
        return null;
    }
}
