package comp2211_coursework.view;

import comp2211_coursework.CSVExporter;
import comp2211_coursework.Controller;
import comp2211_coursework.PDFExporter;
import java.util.ArrayList;
import java.util.Random;

import comp2211_coursework.model.Filter;
import comp2211_coursework.model.MetricsCalculatorModel;
import comp2211_coursework.util.Session;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.text.DecimalFormat;


public class ChartScene extends BaseScene{

  private static final Logger logger = LogManager.getLogger(ChartScene.class);

  private Button settingsButton, returnButton, exportDataButton, exportChartsButton;
  private ComboBox<String> timeBox, graphBox;

  private CSVExporter csvExporter;
  private PDFExporter pdfExporter;

  private final Controller controller;

  private final String metric;
  private boolean admin;
  private String username;
  private String bounce;

  private Integer campaignId;

  private final BaseScene previousScene;

  private BorderPane graphPane;

  private LineChart<String, Number> graph;

  private CategoryAxis xAxis;

  private NumberAxis yAxis;
  private final Session session;
  private final ArrayList<Filter> filters;

  public ChartScene(ProgramWindow programWindow, Session session, String bounce, Controller controller, String metric, BaseScene dashboardScene, Integer campaignId, ArrayList<Filter> filters){
    super(programWindow);
    this.controller = controller;
    this.metric = metric;
    this.previousScene = dashboardScene;
    this.session = session;
    this.bounce = bounce;
    this.campaignId = campaignId;
    this.filters = filters;

    logger.info("Setting up scene");
  }

  public void build() {
    logger.info("Building " + this.getClass().getName());

    root = new ScalarPane(programWindow.getWidth(), programWindow.getHeight());

    var screen = new BorderPane();
    screen.setMaxWidth(programWindow.getWidth());
    screen.setMaxHeight(programWindow.getHeight());
    screen.getStyleClass().add("screen");
    root.getChildren().add(screen);

    var title = new Label("Charts");
    title.getStyleClass().add("title");

    var vBoxTitle = new VBox(10);
    vBoxTitle.setAlignment(Pos.CENTER);
    vBoxTitle.getChildren().add(title);

    Image image = new Image("/Images/Cog.jpg");
    ImageView imageView = new ImageView(image);
    imageView.setFitWidth(programWindow.getWidth()/17.0);
    imageView.setFitHeight(programWindow.getHeight()/17.0);
    imageView.setPreserveRatio(true);

    settingsButton = new Button();
    settingsButton.setGraphic(imageView);
    settingsButton.getStyleClass().add("button");

    returnButton = new Button("X");
    returnButton.getStyleClass().add("button");

    var hBox = new HBox(10);
    hBox.getChildren().addAll(settingsButton, returnButton);

    var screenTop = new BorderPane();
    screenTop.setCenter(vBoxTitle);
    screenTop.setRight(hBox);

    timeBox = new ComboBox<>();
    timeBox.getItems().addAll("Years", "Months", "Weeks", "Days");
    timeBox.setValue("Days");
    timeBox.getStyleClass().add("combo-box");
    timeBox.valueProperty().addListener((observable) -> {updateGraph();});
    var timeInterval = new Label("Time Interval:");
    timeInterval.getStyleClass().add("label");

    graph = buildGraph();
    updateGraph();
    graphPane = new BorderPane();
    graphPane.setCenter(graph);

    graphBox = new ComboBox<>();
    graphBox.getItems().addAll("Line Graph", "Day of the Week Graph");
    graphBox.setValue("Line Graph");
    graphBox.getStyleClass().add("combo-box");
    graphBox.valueProperty().addListener((observable) -> {
      switch (graphBox.getValue()) {
        case "Line Graph" -> graphPane.setCenter(graph);
        case "Day of the Week Graph" -> graphPane.setCenter(buildDayOfTheWeekGraph());
        case "Cost Distribution" -> graphPane.setCenter(buildHistogram());
      }
    });
    if (metric.equals("Total Cost")) {
      graphBox.getItems().add("Cost Distribution");
    }
    var chartLabel = new Label("Chart:");
    timeInterval.getStyleClass().add("label");

    var hBox1 = new HBox(10);
    hBox1.setAlignment(Pos.CENTER);
    hBox1.getChildren().addAll(timeInterval, timeBox, chartLabel, graphBox);



    exportChartsButton = new Button("Export Charts");
    exportChartsButton.getStyleClass().add("button");

    exportDataButton = new Button("Export Data");
    exportDataButton.getStyleClass().add("button");

    var hBox2 = new HBox(10);
    hBox2.setAlignment(Pos.CENTER);
    hBox2.getChildren().addAll(exportChartsButton, exportDataButton);

    var pane = new VBox(10);
    pane.getChildren().addAll(hBox1, graphPane, hBox2);

    screen.setTop(screenTop);
    screen.setCenter(pane);

    initialiseButtonListeners();
  }

  public LineChart<String, Number> buildGraph() {
    xAxis = new CategoryAxis();
    yAxis = new NumberAxis();

    LineChart<String, Number> lineGraph = new LineChart<>(xAxis, yAxis);
    lineGraph.autosize();
    lineGraph.setAnimated(false);
    return lineGraph;
  }

  public void updateGraph() {
    graph.getData().clear();
    xAxis.setLabel(timeBox.getValue());
    yAxis.setLabel(metric);
    ArrayList<Pair<String, Double>> values = getValues(timeBox.getValue());

    XYChart.Series<String, Number> series = new XYChart.Series<>();

    for (Pair<String, Double> pair : values) {
      series.getData().add(new XYChart.Data<>(pair.getKey(), pair.getValue()));
    }
    graph.getData().add(series);
  }

  private ArrayList<Pair<String, Double>> getValues(String timeGranularity) {

    return switch (metric) {
      case "Impressions" -> controller.getValuesOverTime("impressions", timeGranularity, filters, campaignId);
      case "Clicks" -> controller.getValuesOverTime("clicks", timeGranularity, filters, campaignId);
      case "Uniques" -> controller.getValuesOverTime("uniques", timeGranularity, filters, campaignId);
      case "Bounces" -> {
        if (bounce.equals("page")) {
          yield controller.getValuesOverTime("bouncesByPage", timeGranularity, filters, campaignId);
        } else if (bounce.equals("time")) {
          yield controller.getValuesOverTime("bouncesByTime", timeGranularity, filters, campaignId);
        } else {
          yield new ArrayList<>();
        }
      }
      case "Conversions" -> controller.getValuesOverTime("conversions", timeGranularity, filters, campaignId);
      case "Total Cost" -> controller.getValuesOverTime("cost", timeGranularity, filters, campaignId);
      case "CTR" -> controller.getValuesOverTime("ctr", timeGranularity, filters, campaignId);
      case "CPA" -> controller.getValuesOverTime("cpa", timeGranularity, filters, campaignId);
      case "CPC" -> controller.getValuesOverTime("cpc", timeGranularity, filters, campaignId);
      case "CPM" -> controller.getValuesOverTime("cpm", timeGranularity, filters, campaignId);
      case "Bounce Rate" -> {
        if (bounce.equals("page")) {
          yield controller.getValuesOverTime("bounceRateByPage", timeGranularity, filters, campaignId);
        } else if (bounce.equals("time")) {
          yield controller.getValuesOverTime("bounceRateByTime", timeGranularity, filters, campaignId);
        } else {
          yield new ArrayList<>();
        }
      }
      default -> new ArrayList<>();
    };
  }

  public void initialise() {
    logger.info("Initialising " + this.getClass().getName());
  }

  private BarChart<String, Number> buildHistogram() {
    var xAxis = new CategoryAxis();
    xAxis.setLabel("Cost");

    var yAxis = new NumberAxis();
    yAxis.setLabel("Amount");

    BarChart<String, Number> histogram = new BarChart<>(xAxis, yAxis);

    histogram.setAnimated(false);

    var values = controller.getCostDistribution(campaignId);

    XYChart.Series<String, Number> series = new XYChart.Series<>();

    for (Pair<String, Integer> pair : values) {
      series.getData().add(new XYChart.Data<>(pair.getKey(), pair.getValue()));
    }

    histogram.getData().add(series);

    return histogram;
  }

  private BarChart<String, Number> buildDayOfTheWeekGraph() {
    var xAxis = new CategoryAxis();
    xAxis.setLabel("Days");

    var yAxis = new NumberAxis();
    yAxis.setLabel(metric);

    BarChart<String, Number> histogram = new BarChart<>(xAxis, yAxis);

    histogram.setAnimated(false);

    String metricToGet = metric;
    if (metric.equals("Bounces") || metric.equals("Bounce Rate")) {
      metricToGet += bounce;
    }

    var values = controller.getDataPerDayOfTheWeek(metricToGet, filters, campaignId);

    XYChart.Series<String, Number> series = new XYChart.Series<>();

    for (Pair<Integer, Double> pair : values) {
      series.getData().add(new XYChart.Data<>(getDay(pair.getKey()), pair.getValue()));
    }

    histogram.getData().add(series);

    return histogram;
  }

  private String getDay(int day) {
    return switch (day) {
      case 0 -> "Sunday";
      case 1 -> "Monday";
      case 2 -> "Tuesday";
      case 3 -> "Wednesday";
      case 4 -> "Thursday";
      case 5 -> "Friday";
      case 6 -> "Saturday";
      default -> "";
    };
  }

  private BorderPane getGraphToPrint() {
    BorderPane pane = new BorderPane();
    if (graphBox.getValue().equals("Line Graph")) {
      LineChart<String, Number> graph = buildGraph();
      var xAxis = new CategoryAxis();
      xAxis.setLabel(metric);
      var yAxis = new NumberAxis();

      xAxis.setLabel(timeBox.getValue());
      yAxis.setLabel(metric);
      ArrayList<Pair<String, Double>> values = getValues(timeBox.getValue());

      XYChart.Series<String, Number> series = new XYChart.Series<>();

      for (Pair<String, Double> pair : values) {
        series.getData().add(new XYChart.Data<>(pair.getKey(), pair.getValue()));
      }
      graph.getData().add(series);
      pane.setCenter(graph);
    } else if (graphBox.getValue().equals("Day of the Week Graph")) {
      pane.setCenter(buildDayOfTheWeekGraph());
    } else if (graphBox.getValue().equals("Cost Distribution")) {
      pane.setCenter(buildHistogram());
    }
    return pane;
  }

  public void initialiseButtonListeners(){
    returnButton.setOnAction(event -> programWindow.setScene(previousScene));
    settingsButton.setOnAction(event -> programWindow.settingsScene(session, bounce));
    exportChartsButton.setOnAction(event -> PDFExporter.exportFile(programWindow.getStage(), getGraphToPrint()));

    exportDataButton.setOnAction(event -> {
      String uniqueFileName = timeBox.getValue() + "_" + metric + ".csv";
      ArrayList<String> headers = new ArrayList<>();
      headers.add(timeBox.getValue());
      headers.add(metric);

      ArrayList<ArrayList<String>> data = new ArrayList<>();
      ArrayList<String> column1 = new ArrayList<>();
      ArrayList<String> column2 = new ArrayList<>();
      DecimalFormat formatter = new DecimalFormat("#.####");

      if (graphPane.getCenter() instanceof XYChart<?, ?> chart) {
        for (Object s : chart.getData()) {
          XYChart.Series<String, Number> series = (XYChart.Series<String, Number>)s;
          for (XYChart.Data<String, Number> d : series.getData()) {
            column1.add(d.getXValue());
            column2.add(formatter.format(d.getYValue().doubleValue()));
          }
        }
      }
      data.add(column1);
      data.add(column2);

      csvExporter = new CSVExporter(uniqueFileName, data, headers);
      csvExporter.exportFile();
    });
  }

}
