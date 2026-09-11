package guessmarket.ui.fx;

import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.EventKindDTO;
import guessmarket.dto.EventStatusDTO;
import guessmarket.dto.EventSummaryDTO;
import guessmarket.dto.HoldingDTO;
import guessmarket.dto.TradeDTO;
import guessmarket.dto.UserDetailsDTO;
import guessmarket.dto.UserEventInvolvementDTO;
import guessmarket.dto.UserSummaryDTO;
import guessmarket.engine.exception.GuessMarketException;
import guessmarket.ui.fx.util.ChartBinder;
import guessmarket.ui.fx.util.Formats;
import guessmarket.ui.fx.view.LmsrTradeView;
import guessmarket.ui.fx.view.OrderFormView;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class UsersTabController {

    @FXML private TableView<UserSummaryDTO> usersTable;
    @FXML private TableColumn<UserSummaryDTO, String> userNameColumn;
    @FXML private TableColumn<UserSummaryDTO, String> userBalanceColumn;
    @FXML private TableColumn<UserSummaryDTO, String> userMmColumn;
    @FXML private TableColumn<UserSummaryDTO, String> userBlockedColumn;
    @FXML private Label userNameLabel;
    @FXML private Label accountBalanceLabel;
    @FXML private Label blockedLabel;
    @FXML private TableView<UserEventInvolvementDTO> participationTable;
    @FXML private TableColumn<UserEventInvolvementDTO, String> partNameColumn;
    @FXML private TableColumn<UserEventInvolvementDTO, String> partKindColumn;
    @FXML private TableColumn<UserEventInvolvementDTO, String> partStatusColumn;
    @FXML private TableColumn<UserEventInvolvementDTO, String> partRoleColumn;
    @FXML private Label involvementTitle;
    @FXML private Label involvementMeta;
    @FXML private TableView<HoldingDTO> holdingsTable;
    @FXML private TableColumn<HoldingDTO, String> holdOptionColumn;
    @FXML private TableColumn<HoldingDTO, String> holdSharesColumn;
    @FXML private TableColumn<HoldingDTO, String> holdPaidColumn;
    @FXML private TableColumn<HoldingDTO, String> holdCommissionColumn;
    @FXML private TableColumn<HoldingDTO, String> holdValueColumn;
    @FXML private Label totalCommissionPaidLabel;
    @FXML private Label profitLossLabel;
    @FXML private TableView<TradeDTO> userTradesTable;
    @FXML private TableColumn<TradeDTO, String> userTradeOptionColumn;
    @FXML private TableColumn<TradeDTO, String> userTradeQtyColumn;
    @FXML private TableColumn<TradeDTO, String> userTradePaidColumn;
    @FXML private TableColumn<TradeDTO, String> userTradeCommissionColumn;
    @FXML private Label winnerLabel;
    @FXML private VBox tradeHost;
    @FXML private VBox lifecycleBox;
    @FXML private Button openEventButton;
    @FXML private ComboBox<String> winningOptionBox;
    @FXML private Button closeEventButton;
    @FXML private Button createEventButton;
    @FXML private LineChart<Number, Number> balanceChart;
    @FXML private VBox userEventDetailsPane;

    private final LmsrTradeView lmsrTradeView = new LmsrTradeView();
    private final OrderFormView orderFormView = new OrderFormView();
    private AppHost host;
    private String selectedUserName;
    private Integer selectedInvolvementEventId;
    private final Set<Integer> involvedEventIds = new HashSet<>();

    @FXML
    private void initialize() {
        constrain(usersTable, participationTable, holdingsTable, userTradesTable);
        userNameColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getName()));
        userBalanceColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.moneyCents(c.getValue().getCashCents())));
        userMmColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().isMarketMaker() ? "Yes (" + c.getValue().getMarketMakerEventCount() + ")" : "No"));
        userBlockedColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().isBlocked() ? "Blocked" : ""));

        partNameColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getEventName()));
        partKindColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getKind().getDisplayName()));
        partStatusColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getStatus().getDisplayName()));
        partRoleColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(roleLabel(c.getValue())));

        holdOptionColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getOptionName()));
        holdSharesColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(Long.toString(c.getValue().getShares())));
        holdPaidColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.moneyCents(c.getValue().getTotalPaidCents())));
        holdCommissionColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.moneyCents(c.getValue().getTotalCommissionCents())));
        holdValueColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.holdingValue(c.getValue().getValueCents())));

        userTradeOptionColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getOptionName()));
        userTradeQtyColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(Long.toString(c.getValue().getQuantity())));
        userTradePaidColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.moneyCents(c.getValue().getAmountCents())));
        userTradeCommissionColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.moneyCents(c.getValue().getCommissionCents())));

        usersTable.getSelectionModel().selectedItemProperty().addListener((o, a, selected) -> {
            if (selected != null) {
                selectedUserName = selected.getName();
                showUser(selected.getName());
            }
        });
        participationTable.getSelectionModel().selectedItemProperty().addListener((o, a, selected) -> {
            if (selected != null && selectedUserName != null) {
                selectedInvolvementEventId = selected.getEventId();
                showInvolvement(selectedUserName, selected.getEventId());
            }
        });
        openEventButton.setOnAction(e -> openSelected());
        closeEventButton.setOnAction(e -> closeSelected());
        createEventButton.setOnAction(e -> createEvent());
        tradeHost.getChildren().setAll(lmsrTradeView, orderFormView);
        lmsrTradeView.clear();
        orderFormView.clear();
        clearUser();
    }

    public void attach(AppHost host) {
        this.host = host;
    }

    public String selectedUserName() {
        return selectedUserName;
    }

    public void reload(String preferUser, Integer preferEventId) {
        usersTable.getItems().clear();
        if (host == null || !host.isSystemLoaded()) {
            clearUser();
            return;
        }
        usersTable.getItems().setAll(host.engine().getAllUsers());
        UserSummaryDTO match = null;
        if (preferUser != null) {
            for (UserSummaryDTO user : usersTable.getItems()) {
                if (user.getName().equalsIgnoreCase(preferUser)) {
                    match = user;
                    break;
                }
            }
        }
        if (match == null && !usersTable.getItems().isEmpty()) {
            match = usersTable.getItems().get(0);
        }
        if (match != null) {
            usersTable.getSelectionModel().select(match);
            usersTable.scrollTo(match);
            if (preferEventId != null) {
                for (UserEventInvolvementDTO row : participationTable.getItems()) {
                    if (row.getEventId() == preferEventId) {
                        participationTable.getSelectionModel().select(row);
                        break;
                    }
                }
            }
        } else {
            clearUser();
        }
    }

    private void showUser(String userName) {
        UserDetailsDTO details = host.engine().getUserDetails(userName);
        UserSummaryDTO summary = details.getSummary();
        userNameLabel.setText(summary.getName());
        accountBalanceLabel.setText("Account Balance  " + Formats.moneyCents(summary.getCashCents()));
        blockedLabel.setVisible(summary.isBlocked());
        blockedLabel.setManaged(summary.isBlocked());

        involvedEventIds.clear();
        List<UserEventInvolvementDTO> rows = new ArrayList<>();
        for (UserEventInvolvementDTO involvement : details.getInvolvements()) {
            involvedEventIds.add(involvement.getEventId());
            rows.add(involvement);
        }
        for (EventSummaryDTO event : host.engine().getAllEvents()) {
            if (event.getStatus() == EventStatusDTO.ACTIVE && !involvedEventIds.contains(event.getId())) {
                rows.add(host.engine().getUserEventInvolvement(userName, event.getId()));
            }
        }
        participationTable.getItems().setAll(rows);

        UserEventInvolvementDTO keep = null;
        if (selectedInvolvementEventId != null) {
            for (UserEventInvolvementDTO row : rows) {
                if (row.getEventId() == selectedInvolvementEventId) {
                    keep = row;
                    break;
                }
            }
        }
        if (keep == null && !rows.isEmpty()) {
            keep = rows.get(0);
        }
        createEventButton.setDisable(summary.isBlocked());
        ChartBinder.showBalance(balanceChart, details);
        if (keep != null) {
            participationTable.getSelectionModel().select(keep);
        } else {
            clearInvolvement();
        }
    }

    private void showInvolvement(String userName, int eventId) {
        UserEventInvolvementDTO involvement = host.engine().getUserEventInvolvement(userName, eventId);
        EventDetailsDTO event = host.engine().getEventDetails(eventId);
        UserSummaryDTO user = host.engine().getUserDetails(userName).getSummary();
        involvementTitle.setText(involvement.getEventName());
        involvementMeta.setText(involvement.getKind().getDisplayName() + "  |  "
                + involvement.getStatus().getDisplayName()
                + "  |  " + detailsRole(involvement));
        holdingsTable.getItems().setAll(involvement.getHoldings());
        totalCommissionPaidLabel.setText("Commission paid: "
                + Formats.moneyCents(involvement.getTotalCommissionPaidCents()));
        boolean closed = involvement.getStatus() == EventStatusDTO.CLOSED;
        profitLossLabel.setVisible(closed);
        profitLossLabel.setManaged(closed);
        if (closed) {
            profitLossLabel.setText("Profit / loss: " + Formats.signedMoneyCents(involvement.getNetCashFlowCents()));
        }
        userTradesTable.getItems().setAll(involvement.getTradesLatestFirst());
        if (involvement.getWinningOptionName() != null) {
            winnerLabel.setText("Winning option: " + involvement.getWinningOptionName());
            winnerLabel.setVisible(true);
            winnerLabel.setManaged(true);
        } else {
            winnerLabel.setVisible(false);
            winnerLabel.setManaged(false);
        }

        boolean canTrade = !user.isBlocked() && involvement.getStatus() == EventStatusDTO.ACTIVE;
        boolean lmsr = involvement.getKind() == EventKindDTO.LMSR;
        lmsrTradeView.setVisible(lmsr && canTrade);
        lmsrTradeView.setManaged(lmsr && canTrade);
        orderFormView.setVisible(!lmsr && canTrade);
        orderFormView.setManaged(!lmsr && canTrade);
        if (lmsr && canTrade) {
            lmsrTradeView.bind(host, userName, event);
        } else {
            lmsrTradeView.clear();
        }
        if (!lmsr && canTrade) {
            orderFormView.bind(host, userName, event);
        } else {
            orderFormView.clear();
        }

        boolean mm = involvement.isMarketMaker();
        boolean notStarted = involvement.getStatus() == EventStatusDTO.NOT_STARTED;
        boolean active = involvement.getStatus() == EventStatusDTO.ACTIVE;
        openEventButton.setDisable(!(mm && notStarted && !user.isBlocked()));
        closeEventButton.setDisable(!(mm && active && !user.isBlocked()));
        winningOptionBox.getItems().setAll(event.getSummary().getOptionNames());
        if (!winningOptionBox.getItems().isEmpty() && winningOptionBox.getValue() == null) {
            winningOptionBox.getSelectionModel().selectFirst();
        }
        lifecycleBox.setVisible(mm);
        lifecycleBox.setManaged(mm);
        userEventDetailsPane.setDisable(false);
        host.animateDetails(userEventDetailsPane);
        host.animateTrade(userTradesTable);
    }

    private void openSelected() {
        if (selectedUserName == null || selectedInvolvementEventId == null) {
            return;
        }
        try {
            var result = host.engine().openEvent(selectedUserName, selectedInvolvementEventId);
            host.showInfo("Event opened", result.getEventName() + " funded with "
                    + Formats.moneyCents(result.getFundedCents())
                    + (result.getPairsMinted() > 0 ? ", minted " + result.getPairsMinted() + " pair(s)." : "."));
            host.refreshAfterMutation(selectedInvolvementEventId, selectedUserName);
        } catch (GuessMarketException ex) {
            host.showError(ex.getMessage());
        }
    }

    private void createEvent() {
        if (selectedUserName == null) {
            host.showError("Select a user to become the market maker.");
            return;
        }
        CreateEventDialog.open(host, selectedUserName);
    }

    private void closeSelected() {
        if (selectedUserName == null || selectedInvolvementEventId == null) {
            return;
        }
        int optionNumber = winningOptionBox.getSelectionModel().getSelectedIndex() + 1;
        if (optionNumber <= 0) {
            host.showError("Choose the winning option.");
            return;
        }
        try {
            var result = host.engine().closeEvent(selectedUserName, selectedInvolvementEventId, optionNumber);
            host.showInfo("Event closed", "Winner: " + result.getWinningOptionName()
                    + ". Gross payout " + Formats.moneyCents(result.getGrossPayoutCents())
                    + ", leftover returned " + Formats.moneyCents(result.getLeftoverReturnedCents()) + ".");
            host.refreshAfterMutation(selectedInvolvementEventId, selectedUserName);
        } catch (GuessMarketException ex) {
            host.showError(ex.getMessage());
        }
    }

    private String roleLabel(UserEventInvolvementDTO row) {
        if (row.isMarketMaker()) {
            return "Owner / MM";
        }
        if (involvedEventIds.contains(row.getEventId())) {
            return "Participant";
        }
        return "Available";
    }

    private String detailsRole(UserEventInvolvementDTO involvement) {
        if (involvement.isMarketMaker()) {
            return "Market maker";
        }
        if (involvedEventIds.contains(involvement.getEventId())) {
            return "Participant";
        }
        return "Available";
    }

    @SafeVarargs
    private static void constrain(TableView<?>... tables) {
        for (TableView<?> table : tables) {
            table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        }
    }

    private void clearUser() {
        selectedUserName = null;
        involvedEventIds.clear();
        userNameLabel.setText("Single user details");
        accountBalanceLabel.setText("Account Balance");
        blockedLabel.setVisible(false);
        blockedLabel.setManaged(false);
        participationTable.getItems().clear();
        createEventButton.setDisable(true);
        if (balanceChart != null) {
            balanceChart.getData().clear();
        }
        clearInvolvement();
    }

    private void clearInvolvement() {
        selectedInvolvementEventId = null;
        involvementTitle.setText("Single event details and trade");
        involvementMeta.setText("Select a user and an event.");
        holdingsTable.getItems().clear();
        userTradesTable.getItems().clear();
        totalCommissionPaidLabel.setText("");
        profitLossLabel.setVisible(false);
        profitLossLabel.setManaged(false);
        winnerLabel.setVisible(false);
        winnerLabel.setManaged(false);
        lmsrTradeView.clear();
        orderFormView.clear();
        lmsrTradeView.setVisible(false);
        lmsrTradeView.setManaged(false);
        orderFormView.setVisible(false);
        orderFormView.setManaged(false);
        lifecycleBox.setVisible(false);
        lifecycleBox.setManaged(false);
        userEventDetailsPane.setDisable(true);
    }
}