package comp2211_coursework;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;

public class HistogramApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Create axes
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Metrics");
        yAxis.setLabel("Values");

        // Create bar chart
        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Metric Histogram");

        // Sample data (add more if needed)
        Map<String, Number> data = new HashMap<>();
        data.put("Impressions", 10000);
        data.put("Clicks", 800);
        data.put("Uniques", 600);
        data.put("Bounces", 200);
        data.put("Conversions", 100);
        data.put("Total Cost", 5000);

        // Create chart series
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Metrics Data");

        for (Map.Entry<String, Number> entry : data.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        barChart.getData().add(series);

        // Layout
        BorderPane root = new BorderPane();
        root.setCenter(barChart);

        Scene scene = new Scene(root, 900, 600);
        primaryStage.setTitle("Histogram Viewer");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
