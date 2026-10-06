package guessmarket.client.fx;

import guessmarket.dto.UserNameLimits;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;

public final class LoginController {

    @FXML private StackPane loginRoot;
    @FXML private TextField usernameField;
    @FXML private Button loginButton;
    @FXML private ProgressIndicator loginBusyIndicator;
    @FXML private Label loginStatusLabel;
    @FXML private Label loginErrorLabel;

    private GuessMarketApp app;
    private boolean inFlight;

    @FXML
    private void initialize() {
        loginBusyIndicator.managedProperty().bind(loginBusyIndicator.visibleProperty());
        loginButton.setOnAction(e -> submit());
        usernameField.setOnAction(e -> submit());
    }

    void attach(GuessMarketApp app) {
        this.app = app;
    }

    public TextField usernameField() {
        return usernameField;
    }

    public Button loginButton() {
        return loginButton;
    }

    public Label loginErrorLabel() {
        return loginErrorLabel;
    }

    public Label loginStatusLabel() {
        return loginStatusLabel;
    }

    public ProgressIndicator loginBusyIndicator() {
        return loginBusyIndicator;
    }

    public boolean inFlight() {
        return inFlight;
    }

    void readyForInput() {
        inFlight = false;
        loginButton.setDisable(false);
        loginBusyIndicator.setVisible(false);
        loginStatusLabel.setText("");
        loginErrorLabel.setText("");
        usernameField.requestFocus();
    }

    private void submit() {
        if (inFlight || app == null) {
            return;
        }
        String name = UserNameLimits.stripped(usernameField.getText());
        if (name.isEmpty()) {
            loginErrorLabel.setText(UiMessages.USER_NAME_REQUIRED);
            return;
        }
        if (UserNameLimits.tooLong(name)) {
            loginErrorLabel.setText(UserNameLimits.TOO_LONG);
            return;
        }
        inFlight = true;
        loginButton.setDisable(true);
        loginBusyIndicator.setVisible(true);
        loginStatusLabel.setText(UiMessages.SIGNING_IN);
        loginErrorLabel.setText("");
        long epoch = app.session().generation();
        app.api().login(name).whenComplete((account, error) -> Platform.runLater(() -> {
            if (!app.session().isCurrent(epoch)) {
                return;
            }
            inFlight = false;
            loginButton.setDisable(false);
            loginBusyIndicator.setVisible(false);
            if (error != null) {
                loginStatusLabel.setText("");
                loginErrorLabel.setText(UiMessages.of(error));
                return;
            }
            loginStatusLabel.setText("");
            app.showMain(account);
        }));
    }
}
