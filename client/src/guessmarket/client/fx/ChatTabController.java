package guessmarket.client.fx;

import guessmarket.client.ChatViewBuffer;
import guessmarket.dto.ChatDeltaDTO;
import guessmarket.dto.ChatLimits;
import guessmarket.dto.ChatMessageDTO;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class ChatTabController {

    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

    @FXML private TableView<ChatMessageDTO> chatTable;
    @FXML private TableColumn<ChatMessageDTO, String> chatTimeColumn;
    @FXML private TableColumn<ChatMessageDTO, String> chatSenderColumn;
    @FXML private TableColumn<ChatMessageDTO, String> chatTextColumn;
    @FXML private TextArea chatComposeArea;
    @FXML private Button sendChatButton;
    @FXML private ProgressIndicator chatSendBusyIndicator;
    @FXML private Label chatErrorLabel;

    private GuessMarketApp app;
    private boolean sendInFlight;
    private final ChatViewBuffer buffer = new ChatViewBuffer();

    @FXML
    private void initialize() {
        TableSupport.allowHorizontalScroll(chatTable);
        chatTimeColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(formatTime(cell.getValue())));
        chatSenderColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue() == null || cell.getValue().getSender() == null ? "" : cell.getValue().getSender()));
        chatTextColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue() == null || cell.getValue().getText() == null ? "" : cell.getValue().getText()));
        TableSupport.accessibleTextColumn(chatTimeColumn, 80);
        TableSupport.accessibleTextColumn(chatSenderColumn, 100);
        TableSupport.accessibleTextColumn(chatTextColumn, 180);
        chatSendBusyIndicator.managedProperty().bind(chatSendBusyIndicator.visibleProperty());
        sendChatButton.setOnAction(e -> send());
        chatComposeArea.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ENTER && event.isControlDown()) {
                event.consume();
                send();
            }
        });
        chatErrorLabel.setText("");
    }

    void attach(GuessMarketApp app) {
        this.app = app;
    }

    public TableView<ChatMessageDTO> chatTable() {
        return chatTable;
    }

    public TextArea chatComposeArea() {
        return chatComposeArea;
    }

    public Button sendChatButton() {
        return sendChatButton;
    }

    public Label chatErrorLabel() {
        return chatErrorLabel;
    }

    public boolean sendInFlight() {
        return sendInFlight;
    }

    public int seenSequenceCount() {
        return buffer.seenSize();
    }

    public void applyDelta(ChatDeltaDTO delta) {
        if (delta == null || delta.getMessages() == null) {
            return;
        }
        absorbAndShow(delta.getMessages());
    }

    public void applyMessage(ChatMessageDTO message) {
        if (message == null) {
            return;
        }
        absorbAndShow(List.of(message));
    }

    public void clear() {
        sendInFlight = false;
        buffer.clear();
        chatTable.getItems().clear();
        chatComposeArea.clear();
        chatErrorLabel.setText("");
        sendChatButton.setDisable(false);
        chatSendBusyIndicator.setVisible(false);
    }

    private void absorbAndShow(List<ChatMessageDTO> incoming) {
        if (!buffer.absorb(incoming)) {
            return;
        }
        chatTable.getItems().setAll(buffer.snapshot());
        if (!chatTable.getItems().isEmpty()) {
            chatTable.scrollTo(chatTable.getItems().size() - 1);
        }
    }

    private void send() {
        if (sendInFlight || app == null) {
            return;
        }
        String text = ChatLimits.stripped(chatComposeArea.getText());
        if (text.isEmpty()) {
            chatErrorLabel.setText(ChatLimits.EMPTY_MESSAGE);
            return;
        }
        if (ChatLimits.tooLong(text)) {
            chatErrorLabel.setText(ChatLimits.TOO_LONG);
            return;
        }
        sendInFlight = true;
        sendChatButton.setDisable(true);
        chatSendBusyIndicator.setVisible(true);
        chatErrorLabel.setText("");
        long epoch = app.session().generation();
        app.api().postChat(text).whenComplete((posted, error) -> Platform.runLater(() -> {
            if (!app.session().isCurrent(epoch) || !app.session().isLoggedIn()) {
                return;
            }
            sendInFlight = false;
            sendChatButton.setDisable(false);
            chatSendBusyIndicator.setVisible(false);
            if (error != null) {
                if (app.handleFailure(error)) {
                    return;
                }
                chatErrorLabel.setText(UiMessages.of(error));
                return;
            }
            chatComposeArea.clear();
            applyMessage(posted);
        }));
    }

    private static String formatTime(ChatMessageDTO message) {
        if (message == null || message.getCreatedAtEpochMillis() <= 0L) {
            return "";
        }
        return TIME.format(Instant.ofEpochMilli(message.getCreatedAtEpochMillis()));
    }
}
