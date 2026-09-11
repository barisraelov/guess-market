package guessmarket.ui.fx.view;

import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.OptionStateDTO;
import guessmarket.engine.exception.GuessMarketException;
import guessmarket.ui.fx.AppHost;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.io.IOException;

public final class LmsrTradeView extends VBox {

    @FXML private ComboBox<String> lmsrOptionBox;
    @FXML private TextField lmsrQuantityField;
    @FXML private Button buyButton;
    @FXML private Label tradeHint;

    private AppHost host;
    private String userName;
    private int eventId;

    public LmsrTradeView() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("lmsr-trade-view.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Could not load lmsr-trade-view.fxml", e);
        }
        buyButton.setOnAction(e -> buy());
    }

    public void bind(AppHost host, String userName, EventDetailsDTO details) {
        this.host = host;
        this.userName = userName;
        this.eventId = details.getSummary().getId();
        lmsrOptionBox.getItems().clear();
        for (OptionStateDTO option : details.getOptionStates()) {
            lmsrOptionBox.getItems().add(option.getName());
        }
        if (!lmsrOptionBox.getItems().isEmpty() && lmsrOptionBox.getValue() == null) {
            lmsrOptionBox.getSelectionModel().selectFirst();
        }
        setDisable(false);
        tradeHint.setText("Buy shares of one option from the market.");
    }

    public void clear() {
        host = null;
        lmsrOptionBox.getItems().clear();
        lmsrQuantityField.clear();
        setDisable(true);
        tradeHint.setText("");
    }

    private void buy() {
        if (host == null) {
            return;
        }
        int optionNumber = lmsrOptionBox.getSelectionModel().getSelectedIndex() + 1;
        if (optionNumber <= 0) {
            host.showError("Choose an option to buy.");
            return;
        }
        long quantity;
        try {
            quantity = Long.parseLong(lmsrQuantityField.getText().trim());
        } catch (RuntimeException ex) {
            host.showError("Quantity must be a positive whole number.");
            return;
        }
        try {
            var result = host.engine().buyLmsrShares(userName, eventId, optionNumber, quantity);
            String message = "Bought " + result.getQuantity() + " share(s) of "
                    + result.getOptionName() + " for $" + String.format(java.util.Locale.US, "%.2f", result.getSharesCost())
                    + " plus $" + String.format(java.util.Locale.US, "%.2f", result.getCommissionPaid()) + " commission.";
            if (result.isBuyerNowBlocked()) {
                message += " This user is now blocked.";
            }
            host.showInfo("Purchase complete", message);
            host.refreshAfterMutation(eventId, userName);
        } catch (GuessMarketException ex) {
            host.showError(ex.getMessage());
        }
    }
}