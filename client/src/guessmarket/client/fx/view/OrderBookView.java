package guessmarket.client.fx.view;

import guessmarket.client.fx.Formats;
import guessmarket.dto.OrderBookDTO;
import guessmarket.dto.OrderDTO;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.io.IOException;

/**
 * One option's book: statistics, bids and asks.
 */
public final class OrderBookView extends VBox {

    @FXML private Label optionTitle;
    @FXML private VBox statsHost;
    @FXML private TableView<OrderDTO> bidsTable;
    @FXML private TableColumn<OrderDTO, String> bidUserColumn;
    @FXML private TableColumn<OrderDTO, String> bidQtyColumn;
    @FXML private TableColumn<OrderDTO, String> bidPriceColumn;
    @FXML private TableView<OrderDTO> asksTable;
    @FXML private TableColumn<OrderDTO, String> askUserColumn;
    @FXML private TableColumn<OrderDTO, String> askQtyColumn;
    @FXML private TableColumn<OrderDTO, String> askPriceColumn;

    private final BookStatsBar statsBar = new BookStatsBar();

    public OrderBookView() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("order-book-view.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Could not load order-book-view.fxml", e);
        }
        statsHost.getChildren().add(statsBar);
        wire(bidUserColumn, bidQtyColumn, bidPriceColumn);
        wire(askUserColumn, askQtyColumn, askPriceColumn);
    }

    public void setData(OrderBookDTO book, String fallbackTitle) {
        if (book == null) {
            optionTitle.setText(fallbackTitle);
            statsBar.setData(null);
            bidsTable.getItems().clear();
            asksTable.getItems().clear();
            return;
        }
        optionTitle.setText(book.getOptionName() + " order book");
        statsBar.setData(book.getStatistics());
        bidsTable.getItems().setAll(book.getBids());
        asksTable.getItems().setAll(book.getAsks());
    }

    public BookStatsBar statsBar() {
        return statsBar;
    }

    public TableView<OrderDTO> bidsTable() {
        return bidsTable;
    }

    public TableView<OrderDTO> asksTable() {
        return asksTable;
    }

    private static void wire(TableColumn<OrderDTO, String> user,
                             TableColumn<OrderDTO, String> qty,
                             TableColumn<OrderDTO, String> price) {
        user.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getUserName()));
        qty.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Long.toString(c.getValue().getRemainingQuantity())));
        price.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.moneyCents(c.getValue().getPriceCents())));
    }
}
