package guessmarket.client.fx.view;

import javafx.collections.FXCollections;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Short line chart of option prices or account cash. Display only; not used for money math.
 */
public final class PriceChartView extends VBox {

    private static final int MAX_POINTS = 80;

    private final LineChart<Number, Number> chart;
    private final Map<String, List<Double>> series = new LinkedHashMap<>();

    public PriceChartView(String title) {
        NumberAxis x = new NumberAxis();
        x.setLabel("Updates");
        x.setMinorTickVisible(false);
        NumberAxis y = new NumberAxis();
        y.setForceZeroInRange(false);
        chart = new LineChart<>(x, y);
        chart.setTitle(title);
        chart.setAnimated(false);
        chart.setCreateSymbols(false);
        chart.setLegendVisible(true);
        chart.setPrefHeight(180);
        chart.setMinHeight(140);
        getChildren().add(chart);
    }

    public LineChart<Number, Number> chart() {
        return chart;
    }

    public void clear() {
        series.clear();
        chart.setData(FXCollections.observableArrayList());
    }

    public void append(Map<String, Double> values) {
        if (values == null || values.isEmpty()) {
            return;
        }
        boolean changed = false;
        for (Map.Entry<String, Double> entry : values.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null
                    || Double.isNaN(entry.getValue()) || Double.isInfinite(entry.getValue())) {
                continue;
            }
            List<Double> points = series.computeIfAbsent(entry.getKey(), key -> new ArrayList<>());
            if (!points.isEmpty() && Double.compare(points.get(points.size() - 1), entry.getValue()) == 0) {
                continue;
            }
            points.add(entry.getValue());
            if (points.size() > MAX_POINTS) {
                points.remove(0);
            }
            changed = true;
        }
        if (changed) {
            redraw();
        }
    }

    public int pointCount(String seriesName) {
        List<Double> points = series.get(seriesName);
        return points == null ? 0 : points.size();
    }

    private void redraw() {
        List<XYChart.Series<Number, Number>> drawn = new ArrayList<>();
        for (Map.Entry<String, List<Double>> entry : series.entrySet()) {
            XYChart.Series<Number, Number> line = new XYChart.Series<>();
            line.setName(entry.getKey());
            int x = 1;
            for (Double value : entry.getValue()) {
                line.getData().add(new XYChart.Data<>(x++, value));
            }
            drawn.add(line);
        }
        chart.setData(FXCollections.observableArrayList(drawn));
    }
}
