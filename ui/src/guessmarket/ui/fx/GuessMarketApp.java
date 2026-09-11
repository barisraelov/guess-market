package guessmarket.ui.fx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class GuessMarketApp extends Application {

    private MainController controller;

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(GuessMarketApp.class.getResource("main.fxml"));
        Parent root = loader.load();
        controller = loader.getController();
        controller.setWindow(stage);
        Scene scene = new Scene(root, 1280, 800);
        stage.setTitle("Guess Market");
        stage.setMinWidth(880);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    public MainController controller() {
        return controller;
    }
}