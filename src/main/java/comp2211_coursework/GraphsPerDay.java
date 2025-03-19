package comp2211_coursework;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import java.util.HashMap;
import java.util.Map;

public class GraphsPerDay extends Application {

    // Simulated data for each day
    private Map<String, Map<String, Integer>> dailyData;

    @Override
    public void start(Stage primaryStage) {
        initializeData();

        // UI
        VBox root = new VBox();
        ComboBox<String> daySelector = new ComboBox<>();
        daySelector.getItems().addAll("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");
        daySelector.getSelectionModel().selectFirst();  // default Monday
        Button showChartBtn = new Button("Show Chart");

        // display chart after selecting date
        showChartBtn.setOnAction(e -> showChart(daySelector.getValue()));

        root.getChildren().addAll(daySelector, showChartBtn);

        Scene scene = new Scene(root, 300, 200);
        primaryStage.setTitle("Ad Auction Dashboard");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // initialization of simulation data
    private void initializeData() {
        dailyData = new HashMap<>();

        // example
        dailyData.put("Monday", createDailyData(1000, 150, 50, 120, 500));
        dailyData.put("Tuesday", createDailyData(1200, 160, 60, 130, 550));
        dailyData.put("Wednesday", createDailyData(1400, 180, 70, 140, 600));
        dailyData.put("Thursday", createDailyData(1300, 170, 65, 135, 580));
        dailyData.put("Friday", createDailyData(1100, 155, 55, 125, 530));
        dailyData.put("Saturday", createDailyData(900, 140, 45, 110, 480));
        dailyData.put("Sunday", createDailyData(800, 130, 40, 100, 450));
    }

    // Map:Impressions, Clicks, Bounces, Conversions, Total Cost
    private Map<String, Integer> createDailyData(int impressions, int clicks, int bounces, int conversions, int totalCost) {
        Map<String, Integer> data = new HashMap<>();
        data.put("Impressions", impressions);
        data.put("Clicks", clicks);
        data.put("Bounces", bounces);
        data.put("Conversions", conversions);
        data.put("Total Cost", totalCost);
        return data;
    }

    // graph
    private void showChart(String selectedDay) {
        Map<String, Integer> dataForDay = dailyData.get(selectedDay);

        if (dataForDay != null) {
            // data set
            DefaultCategoryDataset dataset = new DefaultCategoryDataset();
            dataset.addValue(dataForDay.get("Impressions"), "Impressions", selectedDay);
            dataset.addValue(dataForDay.get("Clicks"), "Clicks", selectedDay);
            dataset.addValue(dataForDay.get("Bounces"), "Bounces", selectedDay);
            dataset.addValue(dataForDay.get("Conversions"), "Conversions", selectedDay);
            dataset.addValue(dataForDay.get("Total Cost"), "Total Cost", selectedDay);

            // graph created
            JFreeChart chart = ChartFactory.createBarChart(
                    "Ad Auction Data - " + selectedDay, 
                    "Metric",
                    "Value",
                    dataset,
                    PlotOrientation.VERTICAL,
                    true,
                    true,
                    false
            );

            /* color setting
            CategoryPlot plot = chart.getCategoryPlot();
            BarRenderer renderer = (BarRenderer) plot.getRenderer();

            // each
            renderer.setSeriesPaint(0, Color.RED);  // impressions
            renderer.setSeriesPaint(1, Color.GREEN);  // clicks
            renderer.setSeriesPaint(2, Color.BLUE);  // bounces
            renderer.setSeriesPaint(3, Color.YELLOW);  // conversions
            renderer.setSeriesPaint(4, Color.MAGENTA);  // total Cost
            */
            // swing chart
            SwingUtilities.invokeLater(() -> {
                ChartPanel chartPanel = new ChartPanel(chart);
                chartPanel.setPreferredSize(new java.awt.Dimension(800, 600));

                JFrame frame = new JFrame("Ad Auction Data - " + selectedDay);
                frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                frame.getContentPane().add(chartPanel);
                frame.pack();
                frame.setVisible(true);
            });
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
