package comp2211_coursework.view;

import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.BorderPane;

import java.util.HashMap;
import java.util.Map;
import javafx.scene.layout.StackPane;

public class TestScene extends BaseScene {

    private LineChart<Number, Number> lineChart;
    private NumberAxis xAxis;
    private Map<String, XYChart.Series<Number, Number>> metricData;
    private ComboBox<String> granularitySelector;
    public TestScene(ProgramWindow programWindow) {
        super(programWindow);
    }

    @Override
    public void build() {
        initialise();
    }

    @Override
    public void initialise() {

        root = new StackPane();

        var screen = new BorderPane();
        screen.setMaxWidth(640);
        screen.setMaxHeight(480);
        screen.getStyleClass().add("start-screen");
        root.getChildren().add(screen);

        xAxis = new NumberAxis();
        NumberAxis yAxis = new NumberAxis();
        lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Metric Visualization");

        // Dropdown for metric selection
        ComboBox<String> metricSelector = new ComboBox<>();
        metricSelector.getItems().addAll(
                "Number of Impressions", "Number of Clicks", "Number of Uniques",
                "Number of Bounces", "Number of Conversions", "Total Cost"
        );
        metricSelector.setValue("Number of Impressions");

        // Dropdown
        granularitySelector = new ComboBox<>();
        granularitySelector.getItems().addAll("Daily", "Weekly", "Monthly");
        granularitySelector.setValue("Daily");

        initializeMetricData();

        // Change graph
        metricSelector.setOnAction(event -> updateGraph(metricSelector.getValue()));
        granularitySelector.setOnAction(event -> updateGraph(metricSelector.getValue()));

        // Layout
        screen.setTop(metricSelector);
        screen.setCenter(lineChart);
        screen.setBottom(granularitySelector);

        updateGraph("Number of Impressions");
    }

    private void initializeMetricData() {
        metricData = new HashMap<>();
    }

    private XYChart.Series<Number, Number> generateSampleData(int min, int max, int points, int interval) {
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        for (int i = 0; i < points; i++) {
            series.getData().add(new XYChart.Data<>(i * interval, min + Math.random() * (max - min)));
        }
        return series;
    }

    private void updateGraph(String metric) {
        lineChart.getData().clear();
        int points;
        int interval;
        String label;

        switch (granularitySelector.getValue()) {
            case "Weekly" -> {
                points = 4;
                interval = 7;
                label = "Weeks";
            }
            case "Monthly" -> {
                points = 12;
                interval = 30;
                label = "Months";
            }
            default -> {
                points = 10;
                interval = 1;
                label = "Days";
            }
        }

        xAxis.setLabel(label);
        xAxis.setTickUnit(interval);
        metricData.put(metric, generateSampleData(500, 1000, points, interval));
        lineChart.getData().add(metricData.get(metric));
    }
}

