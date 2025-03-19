package comp2211_coursework;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MetricGraphApp extends Application {

    private LineChart<Number, Number> lineChart;
    private NumberAxis xAxis;
    private ComboBox<String> granularitySelector;

    @Override
    public void start(Stage primaryStage) {
        // Axes
        xAxis = new NumberAxis();
        NumberAxis yAxis = new NumberAxis();
        lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Metric Visualization from SQLite");

        // Dropdown for metric selection
        ComboBox<String> metricSelector = new ComboBox<>();
        metricSelector.getItems().addAll("click_cost", "impression_cost", "conversion");
        metricSelector.setValue("click_cost"); // 设置默认值为有效列名

        // Granularity selector
        granularitySelector = new ComboBox<>();
        granularitySelector.getItems().addAll("Daily", "Weekly", "Monthly");
        granularitySelector.setValue("Daily");

        // Event listeners
        metricSelector.setOnAction(event -> updateGraph(metricSelector.getValue()));
        granularitySelector.setOnAction(event -> updateGraph(metricSelector.getValue()));

        // Layout
        BorderPane root = new BorderPane();
        root.setTop(metricSelector);
        root.setCenter(lineChart);
        root.setBottom(granularitySelector);

        updateGraph("click_cost");

        Scene scene = new Scene(root, 800, 600);
        primaryStage.setTitle("Metric Graph Viewer");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void updateGraph(String metric) {
        lineChart.getData().clear();
        int interval;
        String label;

        switch (granularitySelector.getValue()) {
            case "Weekly" -> {
                interval = 7;
                label = "Weeks";
            }
            case "Monthly" -> {
                interval = 30;
                label = "Months";
            }
            default -> {
                interval = 1;
                label = "Days";
            }
        }

        xAxis.setLabel(label);
        xAxis.setTickUnit(interval);

        XYChart.Series<Number, Number> series = loadDataFromSQLite(metric, interval);
        series.setName(metric);
        lineChart.getData().add(series);
    }

    private XYChart.Series<Number, Number> loadDataFromSQLite(String metric, int interval) {
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        String dbPath = getDatabasePath();
        // `date`
        String query = "SELECT date, " + metric + " FROM impressions";

        try (Connection conn = DriverManager.getConnection(dbPath);
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String date = rs.getString("date");
                double value = rs.getDouble(metric);


                int time = Integer.parseInt(date.replace("-", ""));

                series.getData().add(new XYChart.Data<>(time, value));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return series;
    }


    private String getDatabasePath() {
        String path = "";
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            // Windows
            path = "jdbc:sqlite:identifier.sqlite";
        } else {
            // Linux  or Mac
            path = "jdbc:sqlite:/mnt/data/identifier.sqlite";
        }
        return path;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
