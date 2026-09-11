package guessmarket.ui.fx;

import guessmarket.dto.LoadResultDTO;
import guessmarket.engine.api.GuessMarketEngine;
import guessmarket.engine.exception.GuessMarketException;
import guessmarket.engine.impl.GuessMarketEngineImpl;
import guessmarket.ui.fx.task.LoadFileTask;
import guessmarket.ui.fx.util.SkinSwitcher;
import guessmarket.ui.fx.util.UiAlerts;
import guessmarket.ui.fx.util.UiMotion;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;

public final class MainController implements AppHost {

    @FXML private Button loadFileButton;
    @FXML private TextField loadedFilePathField;
    @FXML private ProgressBar loadProgressBar;
    @FXML private Label loadStatusLabel;
    @FXML private TabPane mainTabs;
    @FXML private ComboBox<String> skinCombo;
    @FXML private CheckBox animationsCheck;
    @FXML private EventsTabController eventsTabController;
    @FXML private UsersTabController usersTabController;

    private final GuessMarketEngine engine = new GuessMarketEngineImpl();
    private Window window;
    private volatile CountDownLatch loadLatch;
    private boolean showDialogs = true;
    private final UiMotion motion = new UiMotion();

    @FXML
    private void initialize() {
        eventsTabController.attach(this);
        usersTabController.attach(this);
        loadFileButton.setOnAction(e -> chooseAndLoad());
        loadedFilePathField.setEditable(false);
        loadedFilePathField.setText("No file loaded");
        loadProgressBar.setProgress(0);
        loadStatusLabel.setText("Choose a system-details XML file.");
        animationsCheck.setSelected(false);
        motion.setEnabled(false);
        animationsCheck.selectedProperty().addListener((o, a, on) -> motion.setEnabled(Boolean.TRUE.equals(on)));
        skinCombo.getItems().setAll(SkinSwitcher.DEFAULT, SkinSwitcher.DARK, SkinSwitcher.CONTRAST);
        skinCombo.getSelectionModel().select(SkinSwitcher.DEFAULT);
        skinCombo.setOnAction(e -> {
            if (window != null && window.getScene() != null) {
                SkinSwitcher.apply(window.getScene(), skinCombo.getValue());
            }
        });
    }

    public void setWindow(Window window) {
        this.window = window;
    }

    public void setShowDialogs(boolean showDialogs) {
        this.showDialogs = showDialogs;
    }

    public TabPane mainTabs() {
        return mainTabs;
    }

    @Override
    public GuessMarketEngine engine() {
        return engine;
    }

    @Override
    public boolean isSystemLoaded() {
        return engine.isSystemLoaded();
    }

    @Override
    public Window window() {
        return window;
    }

    @Override
    public void refreshAfterMutation(Integer selectedEventId, String selectedUserName) {
        eventsTabController.reload(selectedEventId);
        usersTabController.reload(selectedUserName, selectedEventId);
    }

    @Override
    public UiMotion motion() {
        return motion;
    }

    @Override
    public void animateDetails(Node node) {
        motion.slideIn(node);
    }

    @Override
    public void animateTrade(TableView<?> table) {
        motion.pulseNewestRow(table);
    }

    @Override
    public void showError(String message) {
        if (showDialogs) {
            UiAlerts.error(window, message);
        }
    }

    @Override
    public void showInfo(String title, String message) {
        if (showDialogs) {
            UiAlerts.info(window, title, message);
        }
    }

    public CountDownLatch loadFile(File file) {
        CountDownLatch latch = new CountDownLatch(1);
        loadLatch = latch;
        if (file == null) {
            latch.countDown();
            return latch;
        }
        loadFileButton.setDisable(true);
        LoadFileTask task = new LoadFileTask(engine, file.getAbsolutePath());
        loadProgressBar.progressProperty().unbind();
        loadStatusLabel.textProperty().unbind();
        loadProgressBar.progressProperty().bind(task.progressProperty());
        loadStatusLabel.textProperty().bind(task.messageProperty());
        task.setOnSucceeded(e -> {
            unbindLoad();
            LoadResultDTO result = task.getValue();
            loadedFilePathField.setText(result.getFilePath());
            refreshAfterMutation(null, null);
            loadFileButton.setDisable(false);
            motion.fadeIn(mainTabs);
            showInfo("File loaded",
                    result.getEventsLoaded() + " events and " + result.getUsersLoaded()
                            + " users were loaded from:" + System.lineSeparator() + result.getFilePath());
            latch.countDown();
        });
        task.setOnFailed(e -> {
            unbindLoad();
            loadFileButton.setDisable(false);
            Throwable error = task.getException();
            String message = error instanceof GuessMarketException
                    ? error.getMessage()
                    : (error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage());
            showError(message);
            if (engine.isSystemLoaded()) {
                refreshAfterMutation(eventsTabController.selectedEventId(), usersTabController.selectedUserName());
            }
            latch.countDown();
        });
        Thread worker = new Thread(task, "load-system-details");
        worker.setDaemon(true);
        worker.start();
        return latch;
    }

    private void chooseAndLoad() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Load Guess Market system details");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Guess Market XML (*.xml)", "*.xml"));
        Path samples = Path.of("testdata", "ex2");
        if (samples.toFile().isDirectory()) {
            chooser.setInitialDirectory(samples.toAbsolutePath().toFile());
        }
        File chosen = chooser.showOpenDialog(window);
        loadFile(chosen);
    }

    private void unbindLoad() {
        loadProgressBar.progressProperty().unbind();
        loadStatusLabel.textProperty().unbind();
        if (loadProgressBar.getProgress() < 0) {
            loadProgressBar.setProgress(0);
        }
    }
}