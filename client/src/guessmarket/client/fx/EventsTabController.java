package guessmarket.client.fx;

import guessmarket.client.fx.view.OrderBookView;
import guessmarket.client.fx.view.ParticipantsView;
import guessmarket.client.fx.view.PriceChartView;
import guessmarket.dto.CommissionTypeDTO;
import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.EventKindDTO;
import guessmarket.dto.EventStatusDTO;
import guessmarket.dto.EventSummaryDTO;
import guessmarket.dto.OptionStateDTO;
import guessmarket.dto.OrderBookDTO;
import guessmarket.dto.OrderDTO;
import guessmarket.dto.SideDTO;
import guessmarket.dto.SnapshotDTO;
import guessmarket.dto.TradeDTO;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
    @FXML private ScrollPane eventDetailsScroll;
    @FXML private Label eventTitle;
    @FXML private Label eventDescription;
    @FXML private Label eventMeta;
    @FXML private Label eventAccountLabel;
    @FXML private Label eventCommissionCollectedLabel;
    @FXML private Label eventWinnerLabel;
    @FXML private VBox mmActionsBox;
    @FXML private Button openEventButton;
    @FXML private ProgressIndicator openBusyIndicator;
    @FXML private ComboBox<String> winningOptionBox;
    @FXML private Button closeEventButton;
    @FXML private ProgressIndicator closeBusyIndicator;
    @FXML private Label mmHintLabel;
    @FXML private VBox lmsrBuyBox;
    @FXML private ComboBox<String> buyOptionBox;
    @FXML private TextField buyQuantityField;
    @FXML private Button buyButton;
    @FXML private ProgressIndicator buyBusyIndicator;
    @FXML private Label buyErrorLabel;
    @FXML private VBox placeOrderBox;
    @FXML private ComboBox<String> placeOptionBox;
    @FXML private ComboBox<String> placeSideBox;
    @FXML private TextField placeQtyField;
    @FXML private TextField placePriceField;
    @FXML private Button placeButton;
    @FXML private ProgressIndicator placeBusyIndicator;
    @FXML private Label placeErrorLabel;
    @FXML private Label tradeHintLabel;
    @FXML private VBox eventChartHost;
    @FXML private TableView<OrderDTO> myOrdersTable;
    @FXML private TableColumn<OrderDTO, String> myOrderIdColumn;
    @FXML private TableColumn<OrderDTO, String> myOrderOptionColumn;
    @FXML private TableColumn<OrderDTO, String> myOrderSideColumn;
    @FXML private TableColumn<OrderDTO, String> myOrderQtyColumn;
    @FXML private TableColumn<OrderDTO, String> myOrderPriceColumn;
    @FXML private TableColumn<OrderDTO, String> myOrderCancelColumn;
    @FXML private TableView<OptionStateDTO> optionStatesTable;
    @FXML private TableColumn<OptionStateDTO, String> optionNameColumn;
    @FXML private TableColumn<OptionStateDTO, String> optionValueColumn;
    @FXML private TableColumn<OptionStateDTO, String> optionSharesColumn;
    @FXML private TableView<TradeDTO> lmsrHistoryTable;
    @FXML private TableColumn<TradeDTO, String> tradeOptionColumn;
    @FXML private TableColumn<TradeDTO, String> tradeQtyColumn;
    @FXML private TableColumn<TradeDTO, String> tradePaidColumn;
    @FXML private FlowPane orderBooksBox;
    @FXML private VBox participantsHost;
    @FXML private VBox eventDetailsPane;

    private final ObservableList<EventSummaryDTO> events = FXCollections.observableArrayList();
    private FilteredList<EventSummaryDTO> filtered;
    private final Map<Integer, EventDetailsDTO> detailsById = new HashMap<>();
    private final OrderBookView option1OrderBook = new OrderBookView();
    private final OrderBookView option2OrderBook = new OrderBookView();
    private final ParticipantsView participantsView = new ParticipantsView();
    private final PriceChartView eventChart = new PriceChartView("Event prices");
    private Integer selectedEventId;
    private boolean applyingSnapshot;
    private GuessMarketApp app;
    private EventDetailsDTO displayed;
    private SnapshotDTO lastSnapshot;
    private boolean tradeInFlight;
    private Integer chartEventId;
    private double detailsVvalue;
    private boolean restoringScroll;

    @FXML
    private void initialize() {
        option1OrderBook.setId("option1OrderBook");
        option2OrderBook.setId("option2OrderBook");
        option1OrderBook.setPrefWidth(360);
        option2OrderBook.setPrefWidth(360);
        orderBooksBox.getChildren().setAll(option1OrderBook, option2OrderBook);
        participantsHost.getChildren().setAll(participantsView);
        eventChart.setId("eventChart");
        eventChartHost.getChildren().setAll(eventChart);

        bindBusy(openBusyIndicator, closeBusyIndicator, buyBusyIndicator, placeBusyIndicator);
        eventDetailsScroll.vvalueProperty().addListener((obs, oldValue, newValue) -> {
            if (applyingSnapshot || restoringScroll || newValue == null) {
                return;
            }
            double value = newValue.doubleValue();
            if (value < 0.02) {
                return;
            }
            detailsVvalue = value;
        });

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
        eventStatusColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getStatus() == null ? "N/A" : c.getValue().getStatus().getDisplayName()));
        eventKindColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getKind() == null ? "N/A" : c.getValue().getKind().getDisplayName()));
        eventCommissionColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getCommissionType() == null ? "N/A"
                        : c.getValue().getCommissionType().getDisplayName()
                        + " " + c.getValue().getCommissionPercent() + "%"));
        eventAccountColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.moneyCents(c.getValue().getAccountBalanceCents())));

        optionNameColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getName()));
        optionValueColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.value(c.getValue().getCurrentValue())));
        optionSharesColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Long.toString(c.getValue().getSharesBought())));

        tradeOptionColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getOptionName()));
        tradeQtyColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(Long.toString(c.getValue().getQuantity())));
        tradePaidColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.moneyCents(c.getValue().getAmountCents())));

        myOrderIdColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(Long.toString(c.getValue().getId())));
        myOrderOptionColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getOptionName()));
        myOrderSideColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getSide() == null ? "N/A" : c.getValue().getSide().getDisplayName()));
        myOrderQtyColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Long.toString(c.getValue().getRemainingQuantity())));
        myOrderPriceColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.moneyCents(c.getValue().getPriceCents())));
        myOrderCancelColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper("Cancel"));
        myOrderCancelColumn.setCellFactory(col -> new TableCell<>() {
            private final Button cancel = new Button("Cancel");

            {
                cancel.setOnAction(e -> {
                    OrderDTO row = getTableRow() == null ? null : getTableRow().getItem();
                    if (row != null) {
                        cancelOrder(row);
                    }
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                    return;
                }
                setGraphic(owns(getTableRow().getItem()) ? cancel : null);
            }
        });

        placeSideBox.getItems().setAll("Buy", "Sell");
        placeSideBox.getSelectionModel().select("Buy");

        filtered = new FilteredList<>(events, e -> true);
        eventsTable.setItems(filtered);
        TableSupport.allowHorizontalScroll(eventsTable);
        TableSupport.accessibleTextColumn(eventNameColumn, 160);
        TableSupport.accessibleTextColumn(eventStatusColumn, 90);
        TableSupport.accessibleTextColumn(eventKindColumn, 100);
        TableSupport.accessibleTextColumn(eventCommissionColumn, 130);
        TableSupport.accessibleTextColumn(eventAccountColumn, 110);
        optionStatesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        lmsrHistoryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        myOrdersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        eventsTable.getSelectionModel().selectedItemProperty().addListener((o, old, selected) -> {
            if (applyingSnapshot) {
                return;
            }
            if (selected != null) {
                selectedEventId = selected.getId();
                showDetails(detailsById.get(selected.getId()));
            } else {
                selectedEventId = null;
                clearDetails();
            }
        });
        openEventButton.setOnAction(e -> openEvent());
        closeEventButton.setOnAction(e -> closeEvent());
        buyButton.setOnAction(e -> buyLmsr());
        placeButton.setOnAction(e -> placeOrder());
        clearDetails();
    }

    void attach(GuessMarketApp app) {
        this.app = app;
    }

    public TableView<EventSummaryDTO> eventsTable() {
        return eventsTable;
    }

    public ScrollPane eventDetailsScroll() {
        return eventDetailsScroll;
    }

    public Integer selectedEventId() {
        return selectedEventId;
    }

    public ToggleButton kindLmsr() {
        return kindLmsr;
    }

    public ToggleButton kindAll() {
        return kindAll;
    }

    public ToggleButton statusAll() {
        return statusAll;
    }

    public ToggleButton statusActive() {
        return statusActive;
    }

    public ToggleButton commissionAll() {
        return commissionAll;
    }

    public Label eventTitle() {
        return eventTitle;
    }

    public OrderBookView option1OrderBook() {
        return option1OrderBook;
    }

    public OrderBookView option2OrderBook() {
        return option2OrderBook;
    }

    public FlowPane orderBooksBox() {
        return orderBooksBox;
    }

    public TableColumn<EventSummaryDTO, String> eventNameColumn() {
        return eventNameColumn;
    }

    public TableColumn<EventSummaryDTO, String> eventStatusColumn() {
        return eventStatusColumn;
    }

    public TableColumn<EventSummaryDTO, String> eventKindColumn() {
        return eventKindColumn;
    }

    public TableColumn<EventSummaryDTO, String> eventCommissionColumn() {
        return eventCommissionColumn;
    }

    public TableColumn<EventSummaryDTO, String> eventAccountColumn() {
        return eventAccountColumn;
    }

    public Button openEventButton() {
        return openEventButton;
    }

    public Button closeEventButton() {
        return closeEventButton;
    }

    public ComboBox<String> winningOptionBox() {
        return winningOptionBox;
    }

    public Button buyButton() {
        return buyButton;
    }

    public ComboBox<String> buyOptionBox() {
        return buyOptionBox;
    }

    public TextField buyQuantityField() {
        return buyQuantityField;
    }

    public Label buyErrorLabel() {
        return buyErrorLabel;
    }

    public VBox lmsrBuyBox() {
        return lmsrBuyBox;
    }

    public Button placeButton() {
        return placeButton;
    }

    public ComboBox<String> placeOptionBox() {
        return placeOptionBox;
    }

    public ComboBox<String> placeSideBox() {
        return placeSideBox;
    }

    public TextField placeQtyField() {
        return placeQtyField;
    }

    public TextField placePriceField() {
        return placePriceField;
    }

    public Label placeErrorLabel() {
        return placeErrorLabel;
    }

    public VBox placeOrderBox() {
        return placeOrderBox;
    }

    public TableView<OrderDTO> myOrdersTable() {
        return myOrdersTable;
    }

    public PriceChartView eventChart() {
        return eventChart;
    }

    public VBox mmActionsBox() {
        return mmActionsBox;
    }

    public Label tradeHintLabel() {
        return tradeHintLabel;
    }

    public Label mmHintLabel() {
        return mmHintLabel;
    }

    public Label eventMeta() {
        return eventMeta;
    }

    public void attemptCancel(OrderDTO order) {
        cancelOrder(order);
    }

    public boolean tradeInFlight() {
        return tradeInFlight;
    }

    public void selectEventById(int eventId) {
        selectedEventId = eventId;
        EventSummaryDTO match = null;
        for (EventSummaryDTO event : filtered) {
            if (event.getId() == eventId) {
                match = event;
                break;
            }
        }
        if (match != null) {
            eventsTable.getSelectionModel().select(match);
            eventsTable.scrollTo(match);
        }
        showDetails(detailsById.get(eventId));
    }

    void applySnapshot(SnapshotDTO snapshot) {
        lastSnapshot = snapshot;
        applyingSnapshot = true;
        double tableScroll = ScrollMemory.vertical(eventsTable);
        double detailsScroll = detailsVvalue;
        String buyQty = buyQuantityField.getText();
        String placeQty = placeQtyField.getText();
        String placePrice = placePriceField.getText();
        String buyOption = buyOptionBox.getValue();
        String placeOption = placeOptionBox.getValue();
        String placeSide = placeSideBox.getValue();
        String winner = winningOptionBox.getValue();
        detailsById.clear();
        events.clear();
        if (snapshot.getEvents() != null) {
            for (EventDetailsDTO details : snapshot.getEvents()) {
                if (details == null || details.getSummary() == null) {
                    continue;
                }
                detailsById.put(details.getSummary().getId(), details);
                events.add(details.getSummary());
            }
        }
        applyFilters();
        EventSummaryDTO match = null;
        if (selectedEventId != null) {
            for (EventSummaryDTO event : filtered) {
                if (event.getId() == selectedEventId) {
                    match = event;
                    break;
                }
            }
        }
        if (match != null) {
            eventsTable.getSelectionModel().select(match);
            showDetails(detailsById.get(match.getId()));
        } else if (selectedEventId != null && detailsById.containsKey(selectedEventId)) {
            eventsTable.getSelectionModel().clearSelection();
            showDetails(detailsById.get(selectedEventId));
        } else if (selectedEventId != null) {
            selectedEventId = null;
            eventsTable.getSelectionModel().clearSelection();
            clearDetails();
        } else {
            eventsTable.getSelectionModel().clearSelection();
        }
        buyQuantityField.setText(buyQty);
        placeQtyField.setText(placeQty);
        placePriceField.setText(placePrice);
        restoreCombo(buyOptionBox, buyOption);
        restoreCombo(placeOptionBox, placeOption);
        if (placeSide != null) {
            placeSideBox.setValue(placeSide);
        }
        restoreCombo(winningOptionBox, winner);
        applyingSnapshot = false;
        restoreScrollLater(eventsTable, tableScroll, eventDetailsScroll, detailsScroll);
    }

    void clear() {
        selectedEventId = null;
        detailsById.clear();
        events.clear();
        lastSnapshot = null;
        displayed = null;
        tradeInFlight = false;
        kindAll.setSelected(true);
        statusAll.setSelected(true);
        commissionAll.setSelected(true);
        applyFilters();
        clearDetails();
        buyQuantityField.setText("");
        placeQtyField.setText("");
        placePriceField.setText("");
        buyErrorLabel.setText("");
        placeErrorLabel.setText("");
        mmHintLabel.setText("");
        openBusyIndicator.setVisible(false);
        closeBusyIndicator.setVisible(false);
        buyBusyIndicator.setVisible(false);
        placeBusyIndicator.setVisible(false);
        eventChart.clear();
        chartEventId = null;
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

    private void showDetails(EventDetailsDTO details) {
        if (details == null || details.getSummary() == null) {
            clearDetails();
            return;
        }
        boolean switched = displayed == null || displayed.getSummary() == null
                || displayed.getSummary().getId() != details.getSummary().getId();
        if (switched && !applyingSnapshot) {
            buyErrorLabel.setText("");
            placeErrorLabel.setText("");
            mmHintLabel.setText("");
        }
        EventSummaryDTO summary = details.getSummary();
        displayed = details;
        selectedEventId = summary.getId();
        eventTitle.setText(summary.getName());
        eventDescription.setText(summary.getDescription() == null ? "" : summary.getDescription());
        eventMeta.setText("Status: " + display(summary.getStatus())
                + "   Type: " + display(summary.getKind())
                + "   Market maker: " + nullToNa(summary.getMarketMakerName())
                + "   Commission: " + display(summary.getCommissionType())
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
        orderBooksBox.setVisible(orderBook);
        orderBooksBox.setManaged(orderBook);

        optionStatesTable.getItems().setAll(details.getOptionStates());
        lmsrHistoryTable.getItems().setAll(details.getTradeHistoryLatestFirst());

        if (orderBook) {
            OrderBookDTO first = details.getOrderBooks().isEmpty() ? null : details.getOrderBooks().get(0);
            OrderBookDTO second = details.getOrderBooks().size() < 2 ? null : details.getOrderBooks().get(1);
            option1OrderBook.setData(first, "Option 1 order book");
            option2OrderBook.setData(second, "Option 2 order book");
        } else {
            option1OrderBook.setData(null, "Option 1 order book");
            option2OrderBook.setData(null, "Option 2 order book");
        }
        participantsView.setData(details);
        fillOptions(summary.getOptionNames(), !switched);
        refreshMyOrders(details);
        syncActions(details);
        recordChart(details, switched);
        eventDetailsPane.setDisable(false);
        if (switched && !applyingSnapshot && app != null && app.animationsEnabled()) {
            FadeTransition fade = new FadeTransition(Duration.millis(140), eventDetailsPane);
            fade.setFromValue(0.35);
            fade.setToValue(1.0);
            fade.play();
        }
    }

    private void clearDetails() {
        displayed = null;
        eventTitle.setText("Event details");
        eventDescription.setText("Select an event.");
        eventMeta.setText("");
        eventAccountLabel.setText("");
        eventCommissionCollectedLabel.setText("");
        eventWinnerLabel.setVisible(false);
        eventWinnerLabel.setManaged(false);
        optionStatesTable.getItems().clear();
        lmsrHistoryTable.getItems().clear();
        option1OrderBook.setData(null, "Option 1 order book");
        option2OrderBook.setData(null, "Option 2 order book");
        orderBooksBox.setVisible(false);
        orderBooksBox.setManaged(false);
        participantsView.setData(null);
        hide(mmActionsBox, lmsrBuyBox, placeOrderBox);
        myOrdersTable.getItems().clear();
        tradeHintLabel.setText("");
        mmHintLabel.setText("");
        eventDetailsPane.setDisable(true);
    }

    private void syncActions(EventDetailsDTO details) {
        EventSummaryDTO summary = details.getSummary();
        boolean mm = isMarketMaker(summary);
        boolean active = summary.getStatus() == EventStatusDTO.ACTIVE;
        boolean notStarted = summary.getStatus() == EventStatusDTO.NOT_STARTED;
        boolean closed = summary.getStatus() == EventStatusDTO.CLOSED;
        boolean lmsr = summary.getKind() == EventKindDTO.LMSR;
        boolean orderBook = summary.getKind() == EventKindDTO.ORDER_BOOK;
        boolean blocked = isBlocked();
        boolean busy = tradeInFlight;

        show(mmActionsBox, mm && (notStarted || active));
        openEventButton.setVisible(mm && notStarted);
        openEventButton.setManaged(mm && notStarted);
        winningOptionBox.setVisible(mm && active);
        winningOptionBox.setManaged(mm && active);
        closeEventButton.setVisible(mm && active);
        closeEventButton.setManaged(mm && active);
        openEventButton.setDisable(busy || !notStarted);
        closeEventButton.setDisable(busy || !active);
        winningOptionBox.setDisable(busy);

        show(lmsrBuyBox, lmsr && active);
        show(placeOrderBox, orderBook && active);
        buyButton.setDisable(busy || blocked);
        placeButton.setDisable(busy || blocked);
        buyOptionBox.setDisable(busy);
        buyQuantityField.setDisable(busy);
        placeOptionBox.setDisable(busy);
        placeSideBox.setDisable(busy);
        placeQtyField.setDisable(busy);
        placePriceField.setDisable(busy);

        if (closed) {
            tradeHintLabel.setText(UiMessages.CLOSED_NO_TRADE);
        } else if (blocked && active) {
            tradeHintLabel.setText(UiMessages.BLOCKED_CANNOT_TRADE);
        } else if (!active && !mm) {
            tradeHintLabel.setText(UiMessages.TRADE_ONLY_ACTIVE);
        } else {
            tradeHintLabel.setText("");
        }
    }

    private void refreshMyOrders(EventDetailsDTO details) {
        List<OrderDTO> mine = new ArrayList<>();
        if (details.getOrderBooks() != null) {
            for (OrderBookDTO book : details.getOrderBooks()) {
                addOwned(mine, book.getBids());
                addOwned(mine, book.getAsks());
            }
        }
        myOrdersTable.getItems().setAll(mine);
    }

    private void addOwned(List<OrderDTO> into, List<OrderDTO> source) {
        if (source == null) {
            return;
        }
        for (OrderDTO order : source) {
            if (owns(order)) {
                into.add(order);
            }
        }
    }

    private void recordChart(EventDetailsDTO details, boolean switched) {
        if (switched || chartEventId == null || chartEventId != details.getSummary().getId()) {
            eventChart.clear();
            chartEventId = details.getSummary().getId();
        }
        Map<String, Double> points = new LinkedHashMap<>();
        if (details.getSummary().getKind() == EventKindDTO.LMSR && details.getOptionStates() != null) {
            for (OptionStateDTO option : details.getOptionStates()) {
                points.put(option.getName(), option.getCurrentValue());
            }
        } else if (details.getOrderBooks() != null) {
            for (OrderBookDTO book : details.getOrderBooks()) {
                if (book.getStatistics() != null && book.getStatistics().getLastCents() != null) {
                    points.put(book.getOptionName(), book.getStatistics().getLastCents() / 100.0);
                }
            }
        }
        if (!points.isEmpty()) {
            eventChart.append(points);
        }
    }

    private void openEvent() {
        if (tradeInFlight || displayed == null || displayed.getSummary() == null) {
            return;
        }
        if (displayed.getSummary().getStatus() != EventStatusDTO.NOT_STARTED) {
            mmHintLabel.setText(UiMessages.OPEN_ONLY_NOT_STARTED);
            return;
        }
        startBusy(openBusyIndicator, UiMessages.OPENING);
        int eventId = displayed.getSummary().getId();
        long epoch = app.session().generation();
        app.api().openEvent(eventId).whenComplete((result, error) -> Platform.runLater(() ->
                finishMutation(epoch, error, result == null ? null : result.getEventAfterOpen(),
                        error == null ? "Event opened." : null)));
    }

    private void closeEvent() {
        if (tradeInFlight || displayed == null || displayed.getSummary() == null) {
            return;
        }
        if (displayed.getSummary().getStatus() != EventStatusDTO.ACTIVE) {
            mmHintLabel.setText(UiMessages.CLOSE_ONLY_ACTIVE);
            return;
        }
        String winner = winningOptionBox.getValue();
        int option = optionNumber(displayed.getSummary(), winner);
        if (option < 1) {
            mmHintLabel.setText(UiMessages.WINNER_REQUIRED);
            return;
        }
        startBusy(closeBusyIndicator, UiMessages.CLOSING);
        int eventId = displayed.getSummary().getId();
        long epoch = app.session().generation();
        app.api().closeEvent(eventId, option).whenComplete((result, error) -> Platform.runLater(() ->
                finishMutation(epoch, error, result == null ? null : result.getEventAfterClose(),
                        error == null ? "Event closed." : null)));
    }

    private void buyLmsr() {
        if (tradeInFlight || displayed == null || displayed.getSummary() == null) {
            return;
        }
        if (isBlocked()) {
            buyErrorLabel.setText(UiMessages.BLOCKED_CANNOT_TRADE);
            return;
        }
        if (displayed.getSummary().getKind() != EventKindDTO.LMSR) {
            buyErrorLabel.setText(UiMessages.LMSR_ONLY);
            return;
        }
        if (displayed.getSummary().getStatus() != EventStatusDTO.ACTIVE) {
            buyErrorLabel.setText(UiMessages.TRADE_ONLY_ACTIVE);
            return;
        }
        String optionName = buyOptionBox.getValue();
        int option = optionNumber(displayed.getSummary(), optionName);
        Long quantity = MoneyInput.parsePositiveQuantity(buyQuantityField.getText());
        if (option < 1) {
            buyErrorLabel.setText(UiMessages.OPTION_REQUIRED);
            return;
        }
        if (quantity == null) {
            buyErrorLabel.setText(UiMessages.QUANTITY_POSITIVE);
            return;
        }
        buyErrorLabel.setText("");
        startBusy(buyBusyIndicator, UiMessages.BUYING);
        int eventId = displayed.getSummary().getId();
        long epoch = app.session().generation();
        app.api().buyLmsrShares(eventId, option, quantity).whenComplete((result, error) -> Platform.runLater(() ->
                finishMutation(epoch, error, result == null ? null : result.getEventAfterPurchase(),
                        error == null ? "Purchase completed." : null)));
    }

    private void placeOrder() {
        if (tradeInFlight || displayed == null || displayed.getSummary() == null) {
            return;
        }
        if (isBlocked()) {
            placeErrorLabel.setText(UiMessages.BLOCKED_CANNOT_TRADE);
            return;
        }
        if (displayed.getSummary().getKind() != EventKindDTO.ORDER_BOOK) {
            placeErrorLabel.setText(UiMessages.ORDER_BOOK_ONLY);
            return;
        }
        if (displayed.getSummary().getStatus() != EventStatusDTO.ACTIVE) {
            placeErrorLabel.setText(UiMessages.TRADE_ONLY_ACTIVE);
            return;
        }
        String optionName = placeOptionBox.getValue();
        int option = optionNumber(displayed.getSummary(), optionName);
        String sideText = placeSideBox.getValue();
        SideDTO side = "Sell".equals(sideText) ? SideDTO.SELL : "Buy".equals(sideText) ? SideDTO.BUY : null;
        Long quantity = MoneyInput.parsePositiveQuantity(placeQtyField.getText());
        Long priceCents = MoneyInput.parseDollarsToCents(placePriceField.getText());
        if (option < 1) {
            placeErrorLabel.setText(UiMessages.OPTION_REQUIRED);
            return;
        }
        if (side == null) {
            placeErrorLabel.setText(UiMessages.SIDE_REQUIRED);
            return;
        }
        if (quantity == null) {
            placeErrorLabel.setText(UiMessages.QUANTITY_POSITIVE);
            return;
        }
        if (priceCents == null) {
            placeErrorLabel.setText(UiMessages.PRICE_DOLLARS);
            return;
        }
        placeErrorLabel.setText("");
        startBusy(placeBusyIndicator, UiMessages.PLACING);
        int eventId = displayed.getSummary().getId();
        long epoch = app.session().generation();
        app.api().placeOrder(eventId, option, side, quantity, priceCents)
                .whenComplete((result, error) -> Platform.runLater(() ->
                        finishMutation(epoch, error, result == null ? null : result.getEventAfterOrder(),
                                error == null ? "Order submitted." : null)));
    }

    private void cancelOrder(OrderDTO order) {
        if (tradeInFlight || displayed == null || displayed.getSummary() == null || order == null) {
            return;
        }
        if (!owns(order)) {
            placeErrorLabel.setText(UiMessages.OWN_ORDERS_ONLY);
            return;
        }
        startBusy(placeBusyIndicator, UiMessages.CANCELLING);
        int eventId = displayed.getSummary().getId();
        long epoch = app.session().generation();
        app.api().cancelOrder(eventId, order.getId()).whenComplete((result, error) -> Platform.runLater(() ->
                finishMutation(epoch, error, result == null ? null : result.getEventAfterOrder(),
                        error == null ? "Order cancelled." : null)));
    }

    private void startBusy(ProgressIndicator indicator, String status) {
        tradeInFlight = true;
        indicator.setVisible(true);
        if (app != null) {
            app.mainController().commsStatusLabel().setText(status);
        }
        if (displayed != null) {
            syncActions(displayed);
        }
    }

    private void finishMutation(long epoch, Throwable error, EventDetailsDTO eventAfter, String okStatus) {
        if (app == null || !app.session().isCurrent(epoch) || !app.session().isLoggedIn()) {
            return;
        }
        tradeInFlight = false;
        openBusyIndicator.setVisible(false);
        closeBusyIndicator.setVisible(false);
        buyBusyIndicator.setVisible(false);
        placeBusyIndicator.setVisible(false);
        if (error != null) {
            if (app.handleFailure(error)) {
                return;
            }
            String message = UiMessages.of(error);
            if (lmsrBuyBox.isVisible()) {
                buyErrorLabel.setText(message);
            } else if (placeOrderBox.isVisible()) {
                placeErrorLabel.setText(message);
            } else {
                mmHintLabel.setText(message);
            }
            app.mainController().commsStatusLabel().setText(message);
            if (displayed != null) {
                syncActions(displayed);
            }
            return;
        }
        buyErrorLabel.setText("");
        placeErrorLabel.setText("");
        mmHintLabel.setText("");
        if (okStatus != null) {
            app.mainController().commsStatusLabel().setText(okStatus);
        }
        if (eventAfter != null && eventAfter.getSummary() != null) {
            detailsById.put(eventAfter.getSummary().getId(), eventAfter);
            showDetails(eventAfter);
        }
        app.mainController().refreshSnapshot(epoch);
    }

    private void fillOptions(List<String> names, boolean preserve) {
        List<String> options = names == null ? List.of() : names;
        fillCombo(buyOptionBox, options, preserve);
        fillCombo(placeOptionBox, options, preserve);
        fillCombo(winningOptionBox, options, preserve);
    }

    private static void fillCombo(ComboBox<String> box, List<String> names, boolean preserve) {
        String keep = preserve ? box.getValue() : null;
        box.getItems().setAll(names);
        if (keep != null && names.contains(keep)) {
            box.setValue(keep);
        } else if (!names.isEmpty() && (box.getValue() == null || !names.contains(box.getValue()))) {
            box.getSelectionModel().selectFirst();
        }
    }

    private static void restoreCombo(ComboBox<String> box, String value) {
        if (value != null && box.getItems().contains(value)) {
            box.setValue(value);
        }
    }

    private boolean isMarketMaker(EventSummaryDTO summary) {
        if (app == null || summary == null || summary.getMarketMakerName() == null) {
            return false;
        }
        String me = app.session().userName();
        return me != null && me.equalsIgnoreCase(summary.getMarketMakerName());
    }

    private boolean isBlocked() {
        return lastSnapshot != null && lastSnapshot.getCurrentUser() != null
                && lastSnapshot.getCurrentUser().getSummary() != null
                && lastSnapshot.getCurrentUser().getSummary().isBlocked();
    }

    private boolean owns(OrderDTO order) {
        if (order == null || app == null || order.getUserName() == null) {
            return false;
        }
        String me = app.session().userName();
        return me != null && me.equalsIgnoreCase(order.getUserName());
    }

    static int optionNumber(EventSummaryDTO summary, String optionName) {
        if (summary == null || optionName == null || summary.getOptionNames() == null) {
            return -1;
        }
        List<String> names = summary.getOptionNames();
        for (int i = 0; i < names.size(); i++) {
            if (optionName.equals(names.get(i))) {
                return i + 1;
            }
        }
        return -1;
    }

    private static void show(VBox box, boolean visible) {
        box.setVisible(visible);
        box.setManaged(visible);
    }

    @SafeVarargs
    private static void hide(VBox... boxes) {
        for (VBox box : boxes) {
            box.setVisible(false);
            box.setManaged(false);
        }
    }

    private static void bindBusy(ProgressIndicator... indicators) {
        for (ProgressIndicator indicator : indicators) {
            indicator.managedProperty().bind(indicator.visibleProperty());
        }
    }

    private static String display(EventStatusDTO status) {
        return status == null ? "N/A" : status.getDisplayName();
    }

    private static String display(EventKindDTO kind) {
        return kind == null ? "N/A" : kind.getDisplayName();
    }

    private static String display(CommissionTypeDTO type) {
        return type == null ? "N/A" : type.getDisplayName();
    }

    private static String nullToNa(String value) {
        return value == null || value.isBlank() ? "N/A" : value;
    }

    private void restoreScrollLater(TableView<?> table, double tableScroll,
                                           ScrollPane details, double detailsScroll) {
        restoringScroll = true;
        Runnable restore = () -> {
            if (!Double.isNaN(tableScroll) && tableScroll >= 0.85 && !table.getItems().isEmpty()) {
                table.scrollTo(table.getItems().size() - 1);
            } else {
                ScrollMemory.restore(table, tableScroll);
            }
            details.setVvalue(detailsScroll);
        };
        restore.run();
        Platform.runLater(restore);
        PauseTransition pause = new PauseTransition(Duration.millis(80));
        pause.setOnFinished(e -> restore.run());
        pause.play();
        PauseTransition settle = new PauseTransition(Duration.millis(400));
        settle.setOnFinished(e -> {
            restore.run();
            restoringScroll = false;
        });
        settle.play();
    }
}
