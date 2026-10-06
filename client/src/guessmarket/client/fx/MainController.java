package guessmarket.client.fx;

import guessmarket.dto.SnapshotDTO;
import guessmarket.dto.UserDetailsDTO;
import guessmarket.dto.UserSummaryDTO;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TabPane;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.nio.file.Path;
import java.util.function.Function;

public final class MainController {

    @FXML private Label signedInLabel;
    @FXML private Button uploadFileButton;
    @FXML private ProgressIndicator uploadBusyIndicator;
    @FXML private Label commsStatusLabel;
    @FXML private ComboBox<String> skinBox;
    @FXML private CheckBox animationsCheck;
    @FXML private Button logoutButton;
    @FXML private ProgressIndicator logoutBusyIndicator;
    @FXML private TabPane mainTabs;
    @FXML private EventsTabController eventsTabController;
    @FXML private AccountTabController accountTabController;
    @FXML private ChatTabController chatTabController;

    private GuessMarketApp app;
    private boolean uploadInFlight;
    private boolean logoutInFlight;
    private boolean networkDown;
    private Long lastAppliedStateVersion;
    private Function<Window, File> uploadChooser = this::defaultChooser;

    @FXML
    private void initialize() {
        uploadBusyIndicator.managedProperty().bind(uploadBusyIndicator.visibleProperty());
        logoutBusyIndicator.managedProperty().bind(logoutBusyIndicator.visibleProperty());
        uploadFileButton.setOnAction(e -> chooseAndUpload());
        logoutButton.setOnAction(e -> logout());
        commsStatusLabel.setText(UiMessages.READY);
        skinBox.getItems().setAll(
                SkinManager.Skin.DEFAULT.label(),
                SkinManager.Skin.DARK.label(),
                SkinManager.Skin.HIGH_CONTRAST.label());
        skinBox.getSelectionModel().select(SkinManager.Skin.DEFAULT.label());
        skinBox.setOnAction(e -> {
            if (app != null) {
                app.applySkin(SkinManager.Skin.fromLabel(skinBox.getValue()));
            }
        });
        animationsCheck.setSelected(false);
        animationsCheck.setOnAction(e -> {
            if (app != null) {
                app.setAnimationsEnabled(animationsCheck.isSelected());
            }
        });
    }

    void attach(GuessMarketApp app) {
        this.app = app;
        eventsTabController.attach(app);
        accountTabController.attach(app);
        chatTabController.attach(app);
    }

    public void setUploadChooser(Function<Window, File> chooser) {
        this.uploadChooser = chooser == null ? this::defaultChooser : chooser;
    }

    public Label signedInLabel() {
        return signedInLabel;
    }

    public Button uploadFileButton() {
        return uploadFileButton;
    }

    public ProgressIndicator uploadBusyIndicator() {
        return uploadBusyIndicator;
    }

    public Label commsStatusLabel() {
        return commsStatusLabel;
    }

    public Button logoutButton() {
        return logoutButton;
    }

    public TabPane mainTabs() {
        return mainTabs;
    }

    public EventsTabController eventsTab() {
        return eventsTabController;
    }

    public AccountTabController accountTab() {
        return accountTabController;
    }

    public ChatTabController chatTab() {
        return chatTabController;
    }

    public ComboBox<String> skinBox() {
        return skinBox;
    }

    public CheckBox animationsCheck() {
        return animationsCheck;
    }

    public boolean uploadInFlight() {
        return uploadInFlight;
    }

    public boolean logoutInFlight() {
        return logoutInFlight;
    }

    public boolean networkDown() {
        return networkDown;
    }

    public Long lastAppliedStateVersion() {
        return lastAppliedStateVersion;
    }

    void onSignedIn(UserSummaryDTO account) {
        lastAppliedStateVersion = null;
        signedInLabel.setText("Signed in as " + account.getName());
        commsStatusLabel.getStyleClass().remove("network-down");
        commsStatusLabel.setText(UiMessages.READY);
        networkDown = false;
        selectEventsTab();
    }

    public void selectEventsTab() {
        mainTabs.getSelectionModel().select(0);
    }

    public void selectAccountTab() {
        mainTabs.getSelectionModel().select(1);
    }

    public void selectChatTab() {
        mainTabs.getSelectionModel().select(2);
    }

    void applySnapshot(SnapshotDTO snapshot) {
        if (snapshot == null) {
            return;
        }
        if (networkDown) {
            networkDown = false;
            commsStatusLabel.getStyleClass().remove("network-down");
            commsStatusLabel.setText(UiMessages.READY);
        }
        if (lastAppliedStateVersion != null && lastAppliedStateVersion == snapshot.getStateVersion()) {
            return;
        }
        lastAppliedStateVersion = snapshot.getStateVersion();
        eventsTabController.applySnapshot(snapshot);
        accountTabController.applySnapshot(snapshot);
        if (snapshot.getCurrentUser() != null && snapshot.getCurrentUser().getSummary() != null) {
            signedInLabel.setText("Signed in as " + snapshot.getCurrentUser().getSummary().getName());
        }
    }

    void applyUserDetails(UserDetailsDTO details) {
        accountTabController.applyUserDetails(details);
    }

    void showNetworkIssue(String message) {
        networkDown = true;
        if (!commsStatusLabel.getStyleClass().contains("network-down")) {
            commsStatusLabel.getStyleClass().add("network-down");
        }
        commsStatusLabel.setText(message == null || message.isBlank() ? UiMessages.SERVER_UNREACHABLE : message);
    }

    void resetAfterLogout() {
        lastAppliedStateVersion = null;
        uploadInFlight = false;
        logoutInFlight = false;
        networkDown = false;
        uploadFileButton.setDisable(false);
        logoutButton.setDisable(false);
        uploadBusyIndicator.setVisible(false);
        logoutBusyIndicator.setVisible(false);
        commsStatusLabel.getStyleClass().remove("network-down");
        commsStatusLabel.setText(UiMessages.READY);
        eventsTabController.clear();
        accountTabController.clear();
        chatTabController.clear();
    }

    private void chooseAndUpload() {
        if (uploadInFlight || app == null) {
            return;
        }
        File chosen = uploadChooser.apply(app.window());
        if (chosen == null) {
            return;
        }
        upload(chosen.toPath());
    }

    void upload(Path file) {
        if (uploadInFlight || app == null || file == null) {
            return;
        }
        uploadInFlight = true;
        uploadFileButton.setDisable(true);
        uploadBusyIndicator.setVisible(true);
        commsStatusLabel.getStyleClass().remove("network-down");
        commsStatusLabel.setText(UiMessages.UPLOADING);
        long epoch = app.session().generation();
        app.api().uploadEvents(file).whenComplete((result, error) -> Platform.runLater(() -> {
            if (!app.session().isCurrent(epoch) || !app.session().isLoggedIn()) {
                return;
            }
            uploadInFlight = false;
            uploadFileButton.setDisable(false);
            uploadBusyIndicator.setVisible(false);
            if (error != null) {
                if (app.handleFailure(error)) {
                    return;
                }
                commsStatusLabel.setText(UiMessages.of(error));
                return;
            }
            String baseName = result.getOriginalFileName() == null ? file.getFileName().toString()
                    : result.getOriginalFileName();
            commsStatusLabel.setText(baseName + ": " + result.getEventsAdded() + " events added.");
            refreshSnapshot(epoch);
        }));
    }

    void refreshSnapshot(long epoch) {
        app.api().snapshot().whenComplete((snapshot, error) -> Platform.runLater(() -> {
            if (!app.session().isCurrent(epoch) || !app.session().isLoggedIn()) {
                return;
            }
            if (error != null) {
                if (app.handleFailure(error)) {
                    return;
                }
                showNetworkIssue(UiMessages.of(error));
                return;
            }
            applySnapshot(snapshot);
        }));
    }

    private void logout() {
        if (logoutInFlight || app == null) {
            return;
        }
        logoutInFlight = true;
        logoutButton.setDisable(true);
        logoutBusyIndicator.setVisible(true);
        commsStatusLabel.setText(UiMessages.SIGNING_OUT);
        long epoch = app.session().generation();
        app.api().logout().whenComplete((ignored, error) -> Platform.runLater(() -> {
            if (!app.session().isCurrent(epoch)) {
                return;
            }
            logoutInFlight = false;
            logoutButton.setDisable(false);
            logoutBusyIndicator.setVisible(false);
            if (error != null) {
                if (app.handleFailure(error)) {
                    return;
                }
                commsStatusLabel.setText(UiMessages.of(error));
                return;
            }
            app.returnToLogin();
        }));
    }

    private File defaultChooser(Window owner) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Upload events file");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Guess Market XML (*.xml)", "*.xml"));
        return chooser.showOpenDialog(owner);
    }
}
