package guessmarket.ui.fx;

import guessmarket.dto.CommissionTypeDTO;
import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.EventKindDTO;
import guessmarket.dto.EventStatusDTO;
import guessmarket.dto.EventSummaryDTO;
import guessmarket.dto.OptionStateDTO;
import guessmarket.dto.OrderBookDTO;
import guessmarket.dto.TradeDTO;
import guessmarket.ui.fx.util.ChartBinder;
import guessmarket.ui.fx.util.Formats;
import guessmarket.ui.fx.view.OrderBookView;
import guessmarket.ui.fx.view.ParticipantsView;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

public final class EventsTabController {

    @FXML private ToggleButton kindAll;
    @FXML private ToggleButton kindLmsr;
    @FXML private ToggleButton kindOrderBook;
    @FXML private ToggleButton statusAll;
    @FXML private ToggleButton statusNotStarted;
    @FXML private ToggleButton statusActive;
    @FXML private ToggleButton statusClosed;
    @FXML private ToggleButton commissionAll;
    @FXML private ToggleButton commissionPurchase;
    @FXML private ToggleButton commissionClose;
    @FXML private TableView<EventSummaryDTO> eventsTable;
    @FXML private TableColumn<EventSummaryDTO, String> eventNameColumn;
    @FXML private TableColumn<EventSummaryDTO, String> eventStatusColumn;
    @FXML private TableColumn<EventSummaryDTO, String> eventKindColumn;
    @FXML private TableColumn<EventSummaryDTO, String> eventCommissionColumn;
    @FXML private TableColumn<EventSummaryDTO, String> eventAccountColumn;
    @FXML private Label eventTitle;
    @FXML private Label eventDescription;
    @FXML private Label eventMeta;
    @FXML private Label eventAccountLabel;
    @FXML private Label eventCommissionCollectedLabel;
    @FXML private Label eventWinnerLabel;
    @FXML private TableView<OptionStateDTO> optionStatesTable;
    @FXML private TableColumn<OptionStateDTO, String> optionNameColumn;
    @FXML private TableColumn<OptionStateDTO, String> optionValueColumn;
    @FXML private TableColumn<OptionStateDTO, String> optionSharesColumn;
    @FXML private TableView<TradeDTO> lmsrHistoryTable;
    @FXML private TableColumn<TradeDTO, String> tradeOptionColumn;
    @FXML private TableColumn<TradeDTO, String> tradeQtyColumn;
    @FXML private TableColumn<TradeDTO, String> tradePaidColumn;
    @FXML private VBox lmsrDetailsBox;
    @FXML private FlowPane orderBooksBox;
    @FXML private VBox participantsHost;
    @FXML private VBox eventDetailsPane;
    @FXML private LineChart<Number, Number> priceChart;

    private final ObservableList<EventSummaryDTO> events = FXCollections.observableArrayList();
    private FilteredList<EventSummaryDTO> filtered;
    private final OrderBookView option1OrderBook = new OrderBookView();
    private final OrderBookView option2OrderBook = new OrderBookView();
    private final ParticipantsView participantsView = new ParticipantsView();
    private AppHost host;
    private Integer selectedEventId;

    @FXML
    private void initialize() {
        option1OrderBook.setId("option1OrderBook");
        option2OrderBook.setId("option2OrderBook");
        option1OrderBook.setPrefWidth(360);
        option2OrderBook.setPrefWidth(360);
        orderBooksBox.getChildren().setAll(option1OrderBook, option2OrderBook);
        participantsHost.getChildren().setAll(participantsView);

        ToggleGroup kinds = new ToggleGroup();
        kindAll.setToggleGroup(kinds);
        kindLmsr.setToggleGroup(kinds);
        kindOrderBook.setToggleGroup(kinds);
        kindAll.setSelected(true);

        ToggleGroup statuses = new ToggleGroup();
        statusAll.setToggleGroup(statuses);
        statusNotStarted.setToggleGroup(statuses);
        statusActive.setToggleGroup(statuses);
        statusClosed.setToggleGroup(statuses);
        statusAll.setSelected(true);

        ToggleGroup commissions = new ToggleGroup();
        commissionAll.setToggleGroup(commissions);
        commissionPurchase.setToggleGroup(commissions);
        commissionClose.setToggleGroup(commissions);
        commissionAll.setSelected(true);

        kinds.selectedToggleProperty().addListener((o, a, b) -> applyFilters());
        statuses.selectedToggleProperty().addListener((o, a, b) -> applyFilters());
        commissions.selectedToggleProperty().addListener((o, a, b) -> applyFilters());

        eventNameColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getName()));
        eventStatusColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getStatus().getDisplayName()));
        eventKindColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getKind().getDisplayName()));
        eventCommissionColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getCommissionType().getDisplayName() + " " + c.getValue().getCommissionPercent() + "%"));
        eventAccountColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.moneyCents(c.getValue().getAccountBalanceCents())));

        optionNameColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getName()));
        optionValueColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(Formats.value(c.getValue().getCurrentValue())));
        optionSharesColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(Long.toString(c.getValue().getSharesBought())));

        tradeOptionColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getOptionName()));
        tradeQtyColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(Long.toString(c.getValue().getQuantity())));
        tradePaidColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(Formats.moneyCents(c.getValue().getAmountCents())));

        filtered = new FilteredList<>(events, e -> true);
        eventsTable.setItems(filtered);
        eventsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        optionStatesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        lmsrHistoryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        eventsTable.getSelectionModel().selectedItemProperty().addListener((o, old, selected) -> {
            if (selected != null) {
                selectedEventId = selected.getId();
                showDetails(selected.getId());
            }
        });
        clearDetails();
    }

    public void attach(AppHost host) {
        this.host = host;
    }

    public Integer selectedEventId() {
        return selectedEventId;
    }

    public void reload(Integer preferEventId) {
        events.clear();
        if (host == null || !host.isSystemLoaded()) {
            clearDetails();
            return;
        }
        events.setAll(host.engine().getAllEvents());
        applyFilters();
        EventSummaryDTO match = null;
        if (preferEventId != null) {
            for (EventSummaryDTO event : filtered) {
                if (event.getId() == preferEventId) {
                    match = event;
                    break;
                }
            }
        }
        if (match == null && !filtered.isEmpty()) {
            match = filtered.get(0);
        }
        if (match != null) {
            eventsTable.getSelectionModel().select(match);
            eventsTable.scrollTo(match);
        } else {
            clearDetails();
        }
    }

    private void applyFilters() {
        if (filtered == null) {
            return;
        }
        EventKindDTO kind = kindLmsr.isSelected() ? EventKindDTO.LMSR
                : kindOrderBook.isSelected() ? EventKindDTO.ORDER_BOOK : null;
        EventStatusDTO status = statusNotStarted.isSelected() ? EventStatusDTO.NOT_STARTED
                : statusActive.isSelected() ? EventStatusDTO.ACTIVE
                : statusClosed.isSelected() ? EventStatusDTO.CLOSED : null;
        CommissionTypeDTO commission = commissionPurchase.isSelected() ? CommissionTypeDTO.ON_PURCHASE
                : commissionClose.isSelected() ? CommissionTypeDTO.ON_CLOSE : null;
        filtered.setPredicate(event ->
                (kind == null || event.getKind() == kind)
                        && (status == null || event.getStatus() == status)
                        && (commission == null || event.getCommissionType() == commission));
    }

    private void showDetails(int eventId) {
        EventDetailsDTO details = host.engine().getEventDetails(eventId);
        var summary = details.getSummary();
        eventTitle.setText(summary.getName());
        eventDescription.setText(summary.getDescription());
        eventMeta.setText("Status: " + summary.getStatus().getDisplayName()
                + "   Type: " + summary.getKind().getDisplayName()
                + "   Market maker: " + summary.getMarketMakerName()
                + "   Commission: " + summary.getCommissionType().getDisplayName()
                + " " + summary.getCommissionPercent() + "%");
        eventAccountLabel.setText("Event account: " + Formats.moneyCents(details.getAccountBalanceCents()));
        eventCommissionCollectedLabel.setText("Commission collected: "
                + Formats.moneyCents(details.getTotalCommissionCollectedCents()));
        if (details.getWinningOptionName() != null) {
            eventWinnerLabel.setText("Winning option: " + details.getWinningOptionName());
            eventWinnerLabel.setVisible(true);
            eventWinnerLabel.setManaged(true);
        } else {
            eventWinnerLabel.setVisible(false);
            eventWinnerLabel.setManaged(false);
        }

        boolean orderBook = summary.getKind() == EventKindDTO.ORDER_BOOK;
        lmsrDetailsBox.setVisible(!orderBook);
        lmsrDetailsBox.setManaged(!orderBook);
        orderBooksBox.setVisible(orderBook);
        orderBooksBox.setManaged(orderBook);

        optionStatesTable.getItems().setAll(details.getOptionStates());
        lmsrHistoryTable.getItems().setAll(details.getTradeHistoryLatestFirst());

        if (orderBook) {
            OrderBookDTO first = details.getOrderBooks().isEmpty() ? null : details.getOrderBooks().get(0);
            OrderBookDTO second = details.getOrderBooks().size() < 2 ? null : details.getOrderBooks().get(1);
            option1OrderBook.setData(first, "Option 1 order book");
            option2OrderBook.setData(second, "Option 2 order book");
        }
        participantsView.setData(details);
        eventDetailsPane.setDisable(false);
        ChartBinder.showPrices(priceChart, details);
        host.animateDetails(eventDetailsPane);
        host.animateTrade(lmsrHistoryTable);
    }

    private void clearDetails() {
        selectedEventId = null;
        eventTitle.setText("Event details and trade");
        eventDescription.setText("Load a file and select an event.");
        eventMeta.setText("");
        eventAccountLabel.setText("");
        eventCommissionCollectedLabel.setText("");
        eventWinnerLabel.setVisible(false);
        eventWinnerLabel.setManaged(false);
        optionStatesTable.getItems().clear();
        lmsrHistoryTable.getItems().clear();
        option1OrderBook.setData(null, "Option 1 order book");
        option2OrderBook.setData(null, "Option 2 order book");
        participantsView.setData(null);
        eventDetailsPane.setDisable(true);
        if (priceChart != null) {
            priceChart.getData().clear();
        }
    }
}