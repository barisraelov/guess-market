package guessmarket.client.fx.view;

import guessmarket.client.fx.Formats;
import guessmarket.dto.BookStatsDTO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;

import java.io.IOException;

/**
 * LAST, BID, ASK, MID and SPREAD for one option.
 */
public final class BookStatsBar extends FlowPane {

    @FXML private Label lastValue;
    @FXML private Label bidValue;
    @FXML private Label askValue;
    @FXML private Label midValue;
    @FXML private Label spreadValue;

    public BookStatsBar() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("book-stats-bar.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Could not load book-stats-bar.fxml", e);
        }
    }

    public Label lastValue() {
        return lastValue;
    }

    public Label bidValue() {
        return bidValue;
    }

    public Label askValue() {
        return askValue;
    }

    public Label midValue() {
        return midValue;
    }

    public Label spreadValue() {
        return spreadValue;
    }

    public void setData(BookStatsDTO stats) {
        lastValue.setText("LAST  " + Formats.priceCents(stats == null ? null : stats.getLastCents()));
        bidValue.setText("BID  " + Formats.priceCents(stats == null ? null : stats.getBidCents()));
        askValue.setText("ASK  " + Formats.priceCents(stats == null ? null : stats.getAskCents()));
        midValue.setText("MID  " + Formats.priceCents(stats == null ? null : stats.getMidCents()));
        spreadValue.setText("SPREAD  " + Formats.priceCents(stats == null ? null : stats.getSpreadCents()));
    }
}
