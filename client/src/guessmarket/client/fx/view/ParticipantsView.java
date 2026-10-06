package guessmarket.client.fx.view;

import guessmarket.client.fx.Formats;
import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.HoldingDTO;
import guessmarket.dto.ParticipantDTO;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.List;

public final class ParticipantsView extends VBox {

    @FXML private TableView<ParticipantDTO> participationsTable;
    @FXML private TableColumn<ParticipantDTO, String> participantNameColumn;
    @FXML private TableColumn<ParticipantDTO, String> participantRoleColumn;
    @FXML private TableColumn<ParticipantDTO, String> option1SharesColumn;
    @FXML private TableColumn<ParticipantDTO, String> option1ValueColumn;
    @FXML private TableColumn<ParticipantDTO, String> option2SharesColumn;
    @FXML private TableColumn<ParticipantDTO, String> option2ValueColumn;

    public ParticipantsView() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("participants-view.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Could not load participants-view.fxml", e);
        }
        participationsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        participantNameColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getUserName()));
        participantRoleColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().isMarketMaker() ? "Market maker" : "Trader"));
        option1SharesColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(shares(c.getValue(), 0)));
        option1ValueColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(value(c.getValue(), 0)));
        option2SharesColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(shares(c.getValue(), 1)));
        option2ValueColumn.setCellValueFactory(c -> new ReadOnlyStringWrapper(value(c.getValue(), 1)));
    }

    public void setData(EventDetailsDTO details) {
        if (details == null) {
            participationsTable.getItems().clear();
            return;
        }
        List<String> names = details.getSummary().getOptionNames();
        if (names.size() > 0) {
            option1SharesColumn.setText(names.get(0) + " shares");
            option1ValueColumn.setText(names.get(0) + " value");
        }
        if (names.size() > 1) {
            option2SharesColumn.setText(names.get(1) + " shares");
            option2ValueColumn.setText(names.get(1) + " value");
        }
        participationsTable.getItems().setAll(details.getParticipants());
    }

    private static String shares(ParticipantDTO participant, int index) {
        List<HoldingDTO> holdings = participant.getHoldings();
        return index >= holdings.size() ? "0" : Long.toString(holdings.get(index).getShares());
    }

    private static String value(ParticipantDTO participant, int index) {
        List<HoldingDTO> holdings = participant.getHoldings();
        return index >= holdings.size() ? "N/A" : Formats.holdingValue(holdings.get(index).getValueCents());
    }
}
