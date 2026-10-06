package guessmarket.client.fx;

import guessmarket.client.api.GameApi;
import guessmarket.dto.UserSummaryDTO;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.concurrent.TimeUnit;

public final class GuessMarketApp extends Application {

    public static final double DEFAULT_WIDTH = 1280;
    public static final double DEFAULT_HEIGHT = 800;
    public static final double MIN_WIDTH = 900;
    public static final double MIN_HEIGHT = 620;
    public static final long SHUTDOWN_LOGOUT_SECONDS = 2L;

    public static String baseUrl = GameApi.DEFAULT_BASE_URL;

    private final UiSession session = new UiSession();
    private GameApi api;
    private Stage stage;
    private Scene scene;
    private Parent loginRoot;
    private Parent mainRoot;
    private LoginController loginController;
    private MainController mainController;

    private SkinManager.Skin skin = SkinManager.Skin.DEFAULT;
    private boolean animationsEnabled;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
        this.api = new GameApi(baseUrl);
        wireApi();

        FXMLLoader loginLoader = new FXMLLoader(GuessMarketApp.class.getResource("login.fxml"));
        loginRoot = loginLoader.load();
        loginController = loginLoader.getController();
        loginController.attach(this);

        FXMLLoader mainLoader = new FXMLLoader(GuessMarketApp.class.getResource("main.fxml"));
        mainRoot = mainLoader.load();
        mainController = mainLoader.getController();
        mainController.attach(this);

        scene = new Scene(loginRoot, DEFAULT_WIDTH, DEFAULT_HEIGHT);
        stage.setTitle("Guess Market");
        stage.setMinWidth(MIN_WIDTH);
        stage.setMinHeight(MIN_HEIGHT);
        stage.setWidth(DEFAULT_WIDTH);
        stage.setHeight(DEFAULT_HEIGHT);
        stage.setScene(scene);
        applySkin(skin);
        stage.setOnCloseRequest(event -> {
            event.consume();
            shutdown();
            stage.hide();
        });
        stage.show();
    }

    @Override
    public void stop() {
        shutdown();
    }

    public void applySkin(SkinManager.Skin next) {
        this.skin = next == null ? SkinManager.Skin.DEFAULT : next;
        if (scene != null) {
            SkinManager.apply(scene, this.skin);
        }
        if (loginRoot != null) {
            loginRoot.getStylesheets().clear();
        }
        if (mainRoot != null) {
            mainRoot.getStylesheets().clear();
        }
    }

    public SkinManager.Skin skin() {
        return skin;
    }

    public void setAnimationsEnabled(boolean enabled) {
        this.animationsEnabled = enabled;
    }

    public boolean animationsEnabled() {
        return animationsEnabled;
    }

    public GameApi api() {
        return api;
    }

    public UiSession session() {
        return session;
    }

    public Window window() {
        return stage;
    }

    public Stage stage() {
        return stage;
    }

    public Scene scene() {
        return scene;
    }

    public LoginController loginController() {
        return loginController;
    }

    public MainController mainController() {
        return mainController;
    }

    public boolean isLoginShowing() {
        return scene != null && scene.getRoot() == loginRoot;
    }

    public boolean isMainShowing() {
        return scene != null && scene.getRoot() == mainRoot;
    }

    void showMain(UserSummaryDTO account) {
        session.markLoggedIn(account.getName());
        mainController.onSignedIn(account);
        scene.setRoot(mainRoot);
        applySkin(skin);
        mainController.selectEventsTab();
        if (api != null) {
            api.replayChatFromStart();
        }
    }

    void returnToLogin() {
        returnToLogin(null);
    }

    /**
     * True when the failure is a 401: polling stops, in-flight work is cancelled,
     * and the login screen is shown. Callers must skip further UI updates.
     */
    public boolean handleFailure(Throwable error) {
        if (!UiMessages.unauthorized(error)) {
            return false;
        }
        expireSession();
        return true;
    }

    private void expireSession() {
        if (session.isClosed()) {
            return;
        }
        if (api != null) {
            api.detachSession();
        }
        if (isLoginShowing() && !session.isLoggedIn()) {
            if (loginController != null) {
                loginController.loginErrorLabel().setText(UiMessages.SESSION_ENDED);
            }
            return;
        }
        returnToLogin(UiMessages.SESSION_ENDED);
    }

    void returnToLogin(String notice) {
        session.invalidate();
        mainController.resetAfterLogout();
        scene.setRoot(loginRoot);
        applySkin(skin);
        loginController.readyForInput();
        if (notice != null && !notice.isBlank()) {
            loginController.loginErrorLabel().setText(notice);
        }
    }

    void shutdown() {
        if (!session.beginShutdown()) {
            return;
        }
        try {
            if (api != null) {
                try {
                    api.logout().get(SHUTDOWN_LOGOUT_SECONDS, TimeUnit.SECONDS);
                } catch (Exception ignored) {
                    // best-effort logout so the name is released without waiting for the session timeout
                }
            }
        } finally {
            if (api != null) {
                api.close();
            }
        }
    }

    private void wireApi() {
        api.setSnapshotListener(snapshot -> {
            long epoch = session.generation();
            Platform.runLater(() -> {
                if (!session.isCurrent(epoch) || !session.isLoggedIn() || mainController == null) {
                    return;
                }
                mainController.applySnapshot(snapshot);
            });
        });
        api.setChatListener(delta -> {
            long epoch = session.generation();
            Platform.runLater(() -> {
                if (!session.isCurrent(epoch) || !session.isLoggedIn() || mainController == null) {
                    return;
                }
                mainController.chatTab().applyDelta(delta);
            });
        });
        api.setChatErrorListener(error -> {
            long epoch = session.generation();
            Platform.runLater(() -> {
                if (!session.isCurrent(epoch) || mainController == null) {
                    return;
                }
                if (handleFailure(error)) {
                    return;
                }
                if (!session.isLoggedIn()) {
                    return;
                }
                mainController.chatTab().chatErrorLabel().setText(UiMessages.of(error));
                mainController.showNetworkIssue(UiMessages.of(error));
            });
        });
        api.setRefreshErrorListener(error -> {
            long epoch = session.generation();
            Platform.runLater(() -> {
                if (!session.isCurrent(epoch) || mainController == null) {
                    return;
                }
                if (handleFailure(error)) {
                    return;
                }
                if (!session.isLoggedIn()) {
                    return;
                }
                mainController.showNetworkIssue(UiMessages.of(error));
            });
        });
    }
}
