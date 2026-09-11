package guessmarket.ui.fx.view;

import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.OrderBookDTO;
import guessmarket.dto.OrderDTO;
import guessmarket.dto.OrderResultDTO;
import guessmarket.dto.SideDTO;
import guessmarket.engine.exception.GuessMarketException;
import guessmarket.ui.fx.AppHost;
import guessmarket.ui.fx.util.Formats;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class OrderFormView extends VBox {

    @FXML private ComboBox<String> orderOptionBox;
    @FXML private ComboBox<String> orderSideBox;
    @FXML private TextField orderQuantityField;
    @FXML private TextField orderPriceField;
    @FXML private Button placeButton;
    @FXML private Button cancelButton;
    @FXML private TableView<OrderDTO> ownOrdersTable;
    @FXML private TableColumn<OrderDTO, String> ownIdColumn;
    @FXML private TableColumn<OrderDTO, String> ownOptionColumn;
    @FXML private TableColumn<OrderDTO, String> ownSideColumn;
    @FXML private TableColumn<OrderDTO, String> ownQtyColumn;
    @FXML private TableColumn<OrderDTO, String> ownPriceColumn;
    @FXML private Label formHint;

    private AppHost host;
    private String userName;
    private int eventId;

    public OrderFormView() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("order-form-view.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Could not load order-form-view.fxml", e);
        }
        orderSideBox.getItems().setAll("Buy", "Sell");
        ownOrdersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        ownIdColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(Long.toString(c.getValue().getId())));
        ownOptionColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getOptionName()));
        ownSideColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getSide().getDisplayName()));
        ownQtyColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Long.toString(c.getValue().getRemainingQuantity())));
        ownPriceColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.moneyCents(c.getValue().getPriceCents())));
        placeButton.setOnAction(e -> place());
        cancelButton.setOnAction(e -> cancel());
    }

    public void bind(AppHost host, String userName, EventDetailsDTO details) {
        this.host = host;
        this.userName = userName;
        this.eventId = details.getSummary().getId();
        orderOptionBox.getItems().setAll(details.getSummary().getOptionNames());
        if (!orderOptionBox.getItems().isEmpty() && orderOptionBox.getValue() == null) {
            orderOptionBox.getSelectionModel().selectFirst();
        }
        if (orderSideBox.getValue() == null) {
            orderSideBox.getSelectionModel().selectFirst();
        }
        ownOrdersTable.getItems().setAll(ownOrders(details, userName));
        setDisable(false);
        formHint.setText("Price is per share, between $0.01 and just below the base value.");
    }

    public void clear() {
        host = null;
        orderOptionBox.getItems().clear();
        ownOrdersTable.getItems().clear();
        orderQuantityField.clear();
        orderPriceField.clear();
        setDisable(true);
        formHint.setText("");
    }

    private void place() {
        if (host == null) {
            return;
        }
        int optionNumber = orderOptionBox.getSelectionModel().getSelectedIndex() + 1;
        if (optionNumber <= 0) {
            host.showError("Choose an option.");
            return;
        }
        SideDTO side = "Sell".equals(orderSideBox.getValue()) ? SideDTO.SELL : SideDTO.BUY;
        long quantity;
        long priceCents;
        try {
            quantity = Long.parseLong(orderQuantityField.getText().trim());
            priceCents = Formats.dollarsToCents(orderPriceField.getText());
        } catch (RuntimeException ex) {
            host.showError("Quantity must be a whole number and price must be an amount such as 0.50.");
            return;
        }
        try {
            OrderResultDTO result = host.engine().placeOrder(userName, eventId, optionNumber, side, quantity, priceCents);
            StringBuilder message = new StringBuilder();
            message.append("Order #").append(result.getOrderId()).append(": executed ")
                    .append(result.getExecutedQuantity()).append(" of ").append(result.getRequestedQuantity())
                    .append(", resting ").append(result.getRestingQuantity()).append(".");
            if (result.isSubmitterBlocked()) {
                message.append(" This user is now blocked and their resting orders were cancelled.");
            }
            host.showInfo("Order submitted", message.toString());
            host.refreshAfterMutation(eventId, userName);
        } catch (GuessMarketException ex) {
            host.showError(ex.getMessage());
        }
    }

    private void cancel() {
        if (host == null) {
            return;
        }
        OrderDTO selected = ownOrdersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            host.showError("Select one of your resting orders to cancel.");
            return;
        }
        try {
            host.engine().cancelOrder(userName, eventId, selected.getId());
            host.showInfo("Order cancelled", "Order #" + selected.getId() + " was removed from the book.");
            host.refreshAfterMutation(eventId, userName);
        } catch (GuessMarketException ex) {
            host.showError(ex.getMessage());
        }
    }

    private static List<OrderDTO> ownOrders(EventDetailsDTO details, String userName) {
        List<OrderDTO> own = new ArrayList<>();
        String key = userName.toLowerCase(Locale.ROOT);
        for (OrderBookDTO book : details.getOrderBooks()) {
            for (OrderDTO order : book.getBids()) {
                if (order.getUserName().toLowerCase(Locale.ROOT).equals(key)) {
                    own.add(order);
                }
            }
            for (OrderDTO order : book.getAsks()) {
                if (order.getUserName().toLowerCase(Locale.ROOT).equals(key)) {
                    own.add(order);
                }
            }
        }
        return own;
    }
}
