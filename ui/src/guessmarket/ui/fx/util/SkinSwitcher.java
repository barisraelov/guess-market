package guessmarket.ui.fx.util;

import guessmarket.ui.fx.GuessMarketApp;
import javafx.scene.Scene;

/**
 * Swaps the scene stylesheet between the three bonus skins. The window starts on Default.
 */
public final class SkinSwitcher {

    public static final String DEFAULT = "Default";
    public static final String DARK = "Dark";
    public static final String CONTRAST = "High contrast";

    private SkinSwitcher() {
    }

    public static void apply(Scene scene, String skinName) {
        if (scene == null) {
            return;
        }
        String file = CONTRAST.equals(skinName) ? "contrast.css"
                : DARK.equals(skinName) ? "dark.css"
                : "default.css";
        var resource = GuessMarketApp.class.getResource("css/" + file);
        if (resource == null) {
            throw new IllegalStateException("Missing stylesheet " + file);
        }
        String url = resource.toExternalForm();
        scene.getStylesheets().setAll(url);
        if (scene.getRoot() != null) {
            scene.getRoot().getStylesheets().setAll(url);
        }
    }
}
