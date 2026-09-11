package guessmarket.ui.fx.util;

import guessmarket.dto.AccountEntryDTO;
import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.TradeDTO;
import guessmarket.dto.UserDetailsDTO;
import javafx.collections.FXCollections;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Fills the bonus charts from engine snapshots.
 */
public final class ChartBinder {

    private ChartBinder() {
    }

    public static void showPrices(LineChart<Number, Number> chart, EventDetailsDTO details) {
        chart.getData().clear();
        if (details == null) {
            return;
        }
        List<TradeDTO> chronological = new ArrayList<>(details.getTradeHistoryLatestFirst());
        Collections.reverse(chronological);
        Map<String, XYChart.Series<Number, Number>> seriesByOption = new LinkedHashMap<>();
        int step = 0;
        for (TradeDTO trade : chronological) {
            Double price = priceOf(trade);
            if (price == null) {
                continue;
            }
            step++;
            XYChart.Series<Number, Number> series = seriesByOption.computeIfAbsent(trade.getOptionName(), name -> {
                XYChart.Series<Number, Number> created = new XYChart.Series<>(FXCollections.observableArrayList());
                created.setName(name);
                return created;
            });
            series.getData().add(new XYChart.Data<>(step, price));
        }
        chart.getData().addAll(seriesByOption.values());
    }

    public static void showBalance(LineChart<Number, Number> chart, UserDetailsDTO details) {
        chart.getData().clear();
        if (details == null) {
            return;
        }
        XYChart.Series<Number, Number> series = new XYChart.Series<>(FXCollections.observableArrayList());
        series.setName(details.getSummary().getName());
        for (AccountEntryDTO entry : details.getLedger()) {
            series.getData().add(new XYChart.Data<>(entry.getSequenceNumber(), entry.getBalanceAfterCents() / 100.0));
        }
        chart.getData().add(series);
    }

    private static Double priceOf(TradeDTO trade) {
        if (trade.getPricePerShareCents() != null) {
            return trade.getPricePerShareCents() / 100.0;
        }
        if (trade.getQuantity() <= 0L) {
            return null;
        }
        return trade.getAmountCents() / (100.0 * trade.getQuantity());
    }
}
