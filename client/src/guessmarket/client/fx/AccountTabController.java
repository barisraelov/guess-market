package guessmarket.client.fx;

import guessmarket.client.fx.view.PriceChartView;
import guessmarket.dto.AccountEntryDTO;
import guessmarket.dto.EventStatusDTO;
import guessmarket.dto.HoldingDTO;
import guessmarket.dto.SnapshotDTO;
import guessmarket.dto.TradeDTO;
import guessmarket.dto.UserDetailsDTO;
import guessmarket.dto.UserEventInvolvementDTO;
import guessmarket.dto.UserPresenceDTO;
import guessmarket.dto.UserSummaryDTO;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public final class AccountTabController {

    @FXML private TableView<UserPresenceDTO> accountsTable;
    @FXML private TableColumn<UserPresenceDTO, String> userNameColumn;
    @FXML private TableColumn<UserPresenceDTO, String> userBalanceColumn;
    @FXML private TableColumn<UserPresenceDTO, String> userMmColumn;
    @FXML private TableColumn<UserPresenceDTO, String> userOnlineColumn;
    @FXML private TableColumn<UserPresenceDTO, String> userBlockedColumn;
    @FXML private ScrollPane accountDetailsScroll;
    @FXML private Label userNameLabel;
    @FXML private Label accountBalanceLabel;
    @FXML private Label blockedLabel;
    @FXML private TextField depositAmountField;
    @FXML private Button depositButton;
    @FXML private ProgressIndicator depositBusyIndicator;
    @FXML private Label accountErrorLabel;
    @FXML private TableView<AccountEntryDTO> ledgerTable;
    @FXML private TableColumn<AccountEntryDTO, String> ledgerSeqColumn;
    @FXML private TableColumn<AccountEntryDTO, String> ledgerReasonColumn;
    @FXML private TableColumn<AccountEntryDTO, String> ledgerDeltaColumn;
    @FXML private TableColumn<AccountEntryDTO, String> ledgerBalanceColumn;
    @FXML private TableView<AccountEventRow> participationTable;
    @FXML private TableColumn<AccountEventRow, String> partNameColumn;
    @FXML private TableColumn<AccountEventRow, String> partKindColumn;
    @FXML private TableColumn<AccountEventRow, String> partStatusColumn;
    @FXML private TableColumn<AccountEventRow, String> partRoleColumn;
    @FXML private VBox accountChartHost;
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
    @FXML private VBox userEventDetailsPane;

    private GuessMarketApp app;
    private Integer selectedInvolvementEventId;
    private boolean applyingSnapshot;
    private boolean depositInFlight;
    private UserDetailsDTO currentDetails;
    private SnapshotDTO lastSnapshot;
    private final PriceChartView accountChart = new PriceChartView("Account balance");
    private Long lastChartCents;

    @FXML
    private void initialize() {
        constrain(ledgerTable, participationTable, holdingsTable, userTradesTable);
        TableSupport.allowHorizontalScroll(accountsTable);
        TableSupport.accessibleTextColumn(userNameColumn, 120);
        TableSupport.accessibleTextColumn(userBalanceColumn, 130);
        TableSupport.accessibleTextColumn(userMmColumn, 120);
        TableSupport.accessibleTextColumn(userOnlineColumn, 80);
        TableSupport.accessibleTextColumn(userBlockedColumn, 80);
        depositBusyIndicator.managedProperty().bind(depositBusyIndicator.visibleProperty());
        accountChart.setId("accountChart");
        accountChartHost.getChildren().setAll(accountChart);

        userNameColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getAccount() == null ? "N/A" : c.getValue().getAccount().getName()));
        userBalanceColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getAccount() == null ? "N/A"
                        : Formats.moneyCents(c.getValue().getAccount().getCashCents())));
        userMmColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(marketMaker(c.getValue())));
        userOnlineColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().isOnline() ? "Online" : "Offline"));
        userBlockedColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getAccount() != null && c.getValue().getAccount().isBlocked() ? "Blocked" : ""));

        ledgerSeqColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Integer.toString(c.getValue().getSequenceNumber())));
        ledgerReasonColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getReason() == null ? "N/A" : c.getValue().getReason()));
        ledgerDeltaColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.signedMoneyCents(c.getValue().getDeltaCents())));
        ledgerBalanceColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.moneyCents(c.getValue().getBalanceAfterCents())));

        partNameColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getEventName()));
        partKindColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getKind() == null ? "N/A" : c.getValue().getKind().getDisplayName()));
        partStatusColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getStatus() == null ? "N/A" : c.getValue().getStatus().getDisplayName()));
        partRoleColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().roleLabel()));

        holdOptionColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getOptionName()));
        holdSharesColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(Long.toString(c.getValue().getShares())));
        holdPaidColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.moneyCents(c.getValue().getTotalPaidCents())));
        holdCommissionColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.moneyCents(c.getValue().getTotalCommissionCents())));
        holdValueColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.holdingValue(c.getValue().getValueCents())));

        userTradeOptionColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getOptionName()));
        userTradeQtyColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Long.toString(c.getValue().getQuantity())));
        userTradePaidColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.moneyCents(c.getValue().getAmountCents())));
        userTradeCommissionColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                Formats.moneyCents(c.getValue().getCommissionCents())));

        participationTable.getSelectionModel().selectedItemProperty().addListener((o, a, selected) -> {
            if (applyingSnapshot) {
                return;
            }
            if (selected != null) {
                selectedInvolvementEventId = selected.getEventId();
                showRow(selected);
            }
        });
        depositButton.setOnAction(e -> deposit());
        depositAmountField.setOnAction(e -> deposit());
        clearUser();
    }

    void attach(GuessMarketApp app) {
        this.app = app;
    }

    public TableView<UserPresenceDTO> accountsTable() {
        return accountsTable;
    }

    public TextField depositAmountField() {
        return depositAmountField;
    }

    public Button depositButton() {
        return depositButton;
    }

    public Label accountBalanceLabel() {
        return accountBalanceLabel;
    }

    public Label accountErrorLabel() {
        return accountErrorLabel;
    }

    public TableView<AccountEntryDTO> ledgerTable() {
        return ledgerTable;
    }

    public TableView<AccountEventRow> participationTable() {
        return participationTable;
    }

    public TableView<HoldingDTO> holdingsTable() {
        return holdingsTable;
    }

    public Label involvementTitle() {
        return involvementTitle;
    }

    public Label blockedLabel() {
        return blockedLabel;
    }

    public Label totalCommissionPaidLabel() {
        return totalCommissionPaidLabel;
    }

    public TableColumn<UserPresenceDTO, String> userNameColumn() {
        return userNameColumn;
    }

    public TableColumn<UserPresenceDTO, String> userBalanceColumn() {
        return userBalanceColumn;
    }

    public TableColumn<UserPresenceDTO, String> userMmColumn() {
        return userMmColumn;
    }

    public ScrollPane accountDetailsScroll() {
        return accountDetailsScroll;
    }

    public PriceChartView accountChart() {
        return accountChart;
    }

    public boolean depositInFlight() {
        return depositInFlight;
    }

    void applySnapshot(SnapshotDTO snapshot) {
        applyingSnapshot = true;
        lastSnapshot = snapshot;
        double accountsScroll = ScrollMemory.vertical(accountsTable);
        double detailsScroll = accountDetailsScroll.getVvalue();
        String typed = depositAmountField.getText();
        accountsTable.getItems().setAll(snapshot.getUsers());
        applyUserDetails(snapshot.getCurrentUser());
        depositAmountField.setText(typed);
        applyingSnapshot = false;
        Platform.runLater(() -> {
            ScrollMemory.restore(accountsTable, accountsScroll);
            accountDetailsScroll.setVvalue(detailsScroll);
        });
    }

    void applyUserDetails(UserDetailsDTO details) {
        currentDetails = details;
        if (details == null || details.getSummary() == null) {
            clearUser();
            return;
        }
        UserSummaryDTO summary = details.getSummary();
        userNameLabel.setText(summary.getName());
        accountBalanceLabel.setText("Account Balance  " + Formats.moneyCents(summary.getCashCents()));
        blockedLabel.setVisible(summary.isBlocked());
        blockedLabel.setManaged(summary.isBlocked());
        ledgerTable.getItems().setAll(details.getLedger());
        recordBalance(summary.getCashCents());
        participationTable.getItems().setAll(AccountEventRow.fromSnapshot(details, lastSnapshot));

        AccountEventRow keep = null;
        if (selectedInvolvementEventId != null) {
            for (AccountEventRow row : participationTable.getItems()) {
                if (row.getEventId() == selectedInvolvementEventId) {
                    keep = row;
                    break;
                }
            }
        }
        if (keep != null) {
            participationTable.getSelectionModel().select(keep);
            showRow(keep);
        } else if (selectedInvolvementEventId != null) {
            selectedInvolvementEventId = null;
            participationTable.getSelectionModel().clearSelection();
            clearInvolvement();
        }
        userEventDetailsPane.setDisable(false);
        if (!depositInFlight) {
            depositButton.setDisable(false);
        }
    }

    void clear() {
        selectedInvolvementEventId = null;
        currentDetails = null;
        lastSnapshot = null;
        lastChartCents = null;
        accountChart.clear();
        depositInFlight = false;
        depositButton.setDisable(false);
        depositBusyIndicator.setVisible(false);
        depositAmountField.setText("");
        accountErrorLabel.setText("");
        accountsTable.getItems().clear();
        clearUser();
    }

    private void deposit() {
        if (depositInFlight || app == null) {
            return;
        }
        String text = depositAmountField.getText();
        if (text == null || !text.trim().matches("[1-9][0-9]*")) {
            accountErrorLabel.setText(UiMessages.DEPOSIT_WHOLE_DOLLARS);
            return;
        }
        long dollars;
        try {
            dollars = Long.parseLong(text.trim());
        } catch (NumberFormatException ex) {
            accountErrorLabel.setText(UiMessages.DEPOSIT_WHOLE_DOLLARS);
            return;
        }
        depositInFlight = true;
        depositButton.setDisable(true);
        depositBusyIndicator.setVisible(true);
        accountErrorLabel.setText("");
        long epoch = app.session().generation();
        app.api().depositWholeDollars(dollars).whenComplete((details, error) -> Platform.runLater(() -> {
            if (!app.session().isCurrent(epoch) || !app.session().isLoggedIn()) {
                return;
            }
            depositInFlight = false;
            depositButton.setDisable(false);
            depositBusyIndicator.setVisible(false);
            if (error != null) {
                if (app.handleFailure(error)) {
                    return;
                }
                accountErrorLabel.setText(UiMessages.of(error));
                return;
            }
            applyUserDetails(details);
            app.mainController().commsStatusLabel().setText("Deposit completed.");
            app.api().snapshot().whenComplete((snapshot, snapError) -> Platform.runLater(() -> {
                if (!app.session().isCurrent(epoch) || !app.session().isLoggedIn()) {
                    return;
                }
                if (snapError != null) {
                    if (app.handleFailure(snapError)) {
                        return;
                    }
                    app.mainController().showNetworkIssue(UiMessages.of(snapError));
                    return;
                }
                applySnapshot(snapshot);
            }));
        }));
    }

    private void showRow(AccountEventRow row) {
        if (row == null) {
            clearInvolvement();
            return;
        }
        if (row.available()) {
            involvementTitle.setText(row.getEventName());
            involvementMeta.setText((row.getKind() == null ? "N/A" : row.getKind().getDisplayName())
                    + "  |  "
                    + (row.getStatus() == null ? "N/A" : row.getStatus().getDisplayName())
                    + "  |  " + row.roleLabel());
            holdingsTable.getItems().clear();
            userTradesTable.getItems().clear();
            totalCommissionPaidLabel.setText(UiMessages.AVAILABLE_HINT);
            profitLossLabel.setVisible(false);
            profitLossLabel.setManaged(false);
            winnerLabel.setVisible(false);
            winnerLabel.setManaged(false);
            userEventDetailsPane.setDisable(false);
            if (app != null && !applyingSnapshot) {
                app.mainController().eventsTab().selectEventById(row.getEventId());
            }
            return;
        }
        showInvolvement(row.involvement());
    }

    private void showInvolvement(UserEventInvolvementDTO involvement) {
        if (involvement == null) {
            clearInvolvement();
            return;
        }
        involvementTitle.setText(involvement.getEventName());
        involvementMeta.setText((involvement.getKind() == null ? "N/A" : involvement.getKind().getDisplayName())
                + "  |  "
                + (involvement.getStatus() == null ? "N/A" : involvement.getStatus().getDisplayName())
                + "  |  " + (involvement.isMarketMaker() ? "Market maker" : "Participant"));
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
        userEventDetailsPane.setDisable(false);
    }

    private void clearUser() {
        userNameLabel.setText("Your account");
        accountBalanceLabel.setText("Account Balance");
        blockedLabel.setVisible(false);
        blockedLabel.setManaged(false);
        ledgerTable.getItems().clear();
        participationTable.getItems().clear();
        clearInvolvement();
    }

    private void clearInvolvement() {
        involvementTitle.setText("Selected event");
        involvementMeta.setText("Select an involvement.");
        holdingsTable.getItems().clear();
        userTradesTable.getItems().clear();
        totalCommissionPaidLabel.setText("");
        profitLossLabel.setVisible(false);
        profitLossLabel.setManaged(false);
        winnerLabel.setVisible(false);
        winnerLabel.setManaged(false);
        userEventDetailsPane.setDisable(true);
    }

    private void recordBalance(long cashCents) {
        if (lastChartCents != null && lastChartCents == cashCents) {
            return;
        }
        lastChartCents = cashCents;
        accountChart.append(java.util.Map.of("Balance", cashCents / 100.0));
    }

    private static String marketMaker(UserPresenceDTO row) {
        if (row.getAccount() == null) {
            return "N/A";
        }
        return row.getAccount().isMarketMaker()
                ? "Yes (" + row.getAccount().getMarketMakerEventCount() + ")"
                : "No";
    }

    @SafeVarargs
    private static void constrain(TableView<?>... tables) {
        for (TableView<?> table : tables) {
            table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        }
    }
}
