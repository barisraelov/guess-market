package guessmarket.ui.fx;

import guessmarket.dto.CommissionTypeDTO;
import guessmarket.dto.CreateEventRequest;
import guessmarket.dto.EventKindDTO;
import guessmarket.dto.EventSummaryDTO;
import guessmarket.engine.exception.GuessMarketException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Bonus dialog: the selected user becomes market maker of a newly created event.
 */
public final class CreateEventDialog {

    @FXML private VBox createEventRoot;
    @FXML private Label creatorLabel;
    @FXML private TextField createNameField;
    @FXML private TextArea createDescriptionField;
    @FXML private TextField createOptionOneField;
    @FXML private TextField createOptionTwoField;
    @FXML private TextField createCommissionField;
    @FXML private ComboBox<String> createCommissionTypeBox;
    @FXML private ComboBox<String> createKindBox;
    @FXML private VBox lmsrFields;
    @FXML private TextField createLiquidityField;
    @FXML private VBox orderBookFields;
    @FXML private TextField createInitialField;
    @FXML private TextField createBaseValueField;
    @FXML private CheckBox createMintingBox;
    @FXML private Button createEventSubmitButton;
    @FXML private Button createEventCancelButton;

    private AppHost host;
    private String creatorUserName;
    private Stage stage;

    public static CreateEventDialog open(AppHost host, String creatorUserName) {
        FXMLLoader loader = new FXMLLoader(CreateEventDialog.class.getResource("create-event-dialog.fxml"));
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Could not load create-event-dialog.fxml", e);
        }
        CreateEventDialog controller = loader.getController();
        controller.host = host;
        controller.creatorUserName = creatorUserName;
        controller.creatorLabel.setText("Market maker: " + creatorUserName);
        Stage stage = new Stage();
        controller.stage = stage;
        stage.setTitle("Create event");
        stage.initOwner(host.window());
        stage.initModality(Modality.WINDOW_MODAL);
        Scene scene = new Scene(controller.createEventRoot, 520, 560);
        if (host.window() != null && host.window().getScene() != null) {
            scene.getStylesheets().setAll(host.window().getScene().getStylesheets());
        }
        stage.setScene(scene);
        stage.show();
        return controller;
    }

    @FXML
    private void initialize() {
        createCommissionTypeBox.getItems().setAll("on-purchase", "on-close");
        createCommissionTypeBox.getSelectionModel().selectFirst();
        createKindBox.getItems().setAll("LMSR", "Order Book");
        createKindBox.getSelectionModel().selectFirst();
        createKindBox.valueProperty().addListener((o, a, selected) -> showKindFields());
        createEventSubmitButton.setOnAction(e -> submit());
        createEventCancelButton.setOnAction(e -> {
            if (stage != null) {
                stage.close();
            }
        });
        showKindFields();
    }

    private void showKindFields() {
        boolean lmsr = "LMSR".equals(createKindBox.getValue());
        lmsrFields.setVisible(lmsr);
        lmsrFields.setManaged(lmsr);
        orderBookFields.setVisible(!lmsr);
        orderBookFields.setManaged(!lmsr);
    }

    private void submit() {
        try {
            CreateEventRequest request = new CreateEventRequest(
                    creatorUserName,
                    createNameField.getText(),
                    createDescriptionField.getText(),
                    createOptionOneField.getText(),
                    createOptionTwoField.getText(),
                    parseInt(createCommissionField.getText(), "commission percent"),
                    "on-close".equals(createCommissionTypeBox.getValue())
                            ? CommissionTypeDTO.ON_CLOSE : CommissionTypeDTO.ON_PURCHASE,
                    "Order Book".equals(createKindBox.getValue()) ? EventKindDTO.ORDER_BOOK : EventKindDTO.LMSR,
                    parseOptionalInt(createLiquidityField.getText(), 100),
                    parseOptionalInt(createInitialField.getText(), 0),
                    parseOptionalInt(createBaseValueField.getText(), 1),
                    createMintingBox.isSelected());
            EventSummaryDTO created = host.engine().createEvent(request);
            host.refreshAfterMutation(created.getId(), creatorUserName);
            host.showInfo("Event created", created.getName() + " was created. "
                    + creatorUserName + " is its market maker.");
            stage.close();
        } catch (NumberFormatException ex) {
            host.showError(ex.getMessage());
        } catch (GuessMarketException ex) {
            host.showError(ex.getMessage());
        }
    }

    private static int parseInt(String text, String field) {
        try {
            return Integer.parseInt(text.trim());
        } catch (RuntimeException ex) {
            throw new NumberFormatException(field + " must be a whole number.");
        }
    }

    private static int parseOptionalInt(String text, int fallback) {
        if (text == null || text.trim().isEmpty()) {
            return fallback;
        }
        return Integer.parseInt(text.trim());
    }
}
