package guessmarket.client.fx;

import javafx.scene.Scene;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Default / Dark / High contrast skins. Overlays sit on top of {@code default.css}.
 */
public final class SkinManager {

    public enum Skin {
        DEFAULT("Default"),
        DARK("Dark"),
        HIGH_CONTRAST("High contrast");

        private final String label;

        Skin(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }

        public static Skin fromLabel(String label) {
            for (Skin skin : values()) {
                if (skin.label.equals(label)) {
                    return skin;
                }
            }
            return DEFAULT;
        }
    }

    private SkinManager() {
    }

    public static void apply(Scene scene, Skin skin) {
        if (scene == null) {
            return;
        }
        List<String> sheets = new ArrayList<>();
        add(sheets, "css/default.css");
        if (skin == Skin.DARK) {
            add(sheets, "css/dark.css");
        } else if (skin == Skin.HIGH_CONTRAST) {
            add(sheets, "css/high-contrast.css");
        }
        scene.getStylesheets().setAll(sheets);
    }

    private static void add(List<String> sheets, String resource) {
        URL url = GuessMarketApp.class.getResource(resource);
        if (url != null) {
            sheets.add(url.toExternalForm());
        }
    }
}
