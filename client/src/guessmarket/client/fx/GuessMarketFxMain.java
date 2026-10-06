package guessmarket.client.fx;

import javafx.application.Application;

public final class GuessMarketFxMain {

    private GuessMarketFxMain() {
    }

    public static void main(String[] args) {
        if (args != null && args.length > 0 && args[0] != null && !args[0].isBlank()) {
            GuessMarketApp.baseUrl = args[0].trim();
        }
        Application.launch(GuessMarketApp.class, args);
    }
}
