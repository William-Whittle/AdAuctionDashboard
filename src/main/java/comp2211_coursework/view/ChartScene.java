package comp2211_coursework.view;

import comp2211_coursework.CSVExporter;
import comp2211_coursework.Controller;
import comp2211_coursework.PDFExporter;

import java.time.format.DateTimeFormatter;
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
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Pair;
import javafx.util.converter.LocalDateStringConverter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.text.DecimalFormat;


public class ChartScene extends BaseScene{

  private static final Logger logger = LogManager.getLogger(ChartScene.class);

  private Button settingsButton, returnButton, exportDataButton, exportChartsButton;
  private ComboBox<String> timeBox, graphBox;

  private DatePicker startDate, endDate;
  private ArrayList<CheckBox> genderCheckBoxes, ageCheckBoxes, incomeCheckBoxes, contextCheckBoxes;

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

  private ArrayList<ArrayList<Filter>> allFilters = new ArrayList<>();

  public ChartScene(ProgramWindow programWindow, Session session, String bounce, Controller controller, String metric, BaseScene dashboardScene, Integer campaignId){
    super(programWindow);
    this.controller = controller;
    this.metric = metric;
    this.previousScene = dashboardScene;
    this.session = session;
    this.bounce = bounce;
    this.campaignId = campaignId;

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

    Image image = new Image("/Images/setting.png");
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

    screen.setBottom(hBox1);

    // filters

    var filters = new Label("Filters:");
    filters.getStyleClass().add("title");

    var sDate = new Label("Start Date:");
    sDate.getStyleClass().add("label");


    // date formatter
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    startDate = new DatePicker();
    startDate.setMaxWidth(programWindow.getWidth()/5.0);

    startDate.setConverter(new LocalDateStringConverter(formatter, formatter));

    var eDate = new Label("End Date");
    eDate.getStyleClass().add("label");

    endDate = new DatePicker();
    endDate.setMaxWidth(programWindow.getWidth()/5.0);
    endDate.setConverter(new LocalDateStringConverter(formatter, formatter));

    var gen = new Label("Gender:");
    gen.getStyleClass().add("label");

    var age = new Label("Age:");
    age.getStyleClass().add("label");

    var income = new Label("Income");
    income.getStyleClass().add("label");

    var context = new Label("Context:");
    context.getStyleClass().add("label");

    // setup check boxes

    genderCheckBoxes = new ArrayList<>();
    genderCheckBoxes.add(new CheckBox("Male"));
    genderCheckBoxes.add(new CheckBox("Female"));

    ageCheckBoxes = new ArrayList<>();
    ageCheckBoxes.add(new CheckBox("<25"));
    ageCheckBoxes.add(new CheckBox("25-34"));
    ageCheckBoxes.add(new CheckBox("35-44"));
    ageCheckBoxes.add(new CheckBox("45-54"));
    ageCheckBoxes.add(new CheckBox(">54"));

    incomeCheckBoxes = new ArrayList<>();
    incomeCheckBoxes.add(new CheckBox("Low"));
    incomeCheckBoxes.add(new CheckBox("Medium"));
    incomeCheckBoxes.add(new CheckBox("High"));

    contextCheckBoxes = new ArrayList<>();
    contextCheckBoxes.add(new CheckBox("News"));
    contextCheckBoxes.add(new CheckBox("Shopping"));
    contextCheckBoxes.add(new CheckBox("Social Media"));
    contextCheckBoxes.add(new CheckBox("Blog"));
    contextCheckBoxes.add(new CheckBox("Hobbies"));
    contextCheckBoxes.add(new CheckBox("Travel"));

    var genderGrid = new GridPane();
    genderGrid.setHgap(10);
    genderGrid.setVgap(10);
    for (int i = 0; i < genderCheckBoxes.size(); i++) {
      genderGrid.add(genderCheckBoxes.get(i), i % 3, i / 3);
    }
    var ageGrid = new GridPane();
    ageGrid.setHgap(10);
    ageGrid.setVgap(10);
    for (int i = 0; i < ageCheckBoxes.size(); i++) {
      ageGrid.add(ageCheckBoxes.get(i), i % 3, i / 3);
    }
    var incomeGrid = new GridPane();
    incomeGrid.setHgap(10);
    incomeGrid.setVgap(10);
    for (int i = 0; i < incomeCheckBoxes.size(); i++) {
      incomeGrid.add(incomeCheckBoxes.get(i), i % 3, i / 3);
    }
    var contextGrid = new GridPane();
    contextGrid.setHgap(10);
    contextGrid.setVgap(10);
    for (int i = 0; i < contextCheckBoxes.size(); i++) {
      contextGrid.add(contextCheckBoxes.get(i), i % 3, i / 3);
    }

    var genderBox = new VBox(5);
    genderBox.setAlignment(Pos.CENTER);
    genderBox.getChildren().addAll(gen, genderGrid);

    var ageBox = new VBox(5);
    ageBox.setAlignment(Pos.CENTER);
    ageBox.getChildren().addAll(age, ageGrid);

    var incomeBox = new VBox(5);
    incomeBox.setAlignment(Pos.CENTER);
    incomeBox.getChildren().addAll(income, incomeGrid);

    var contextBox = new VBox(5);
    contextBox.setAlignment(Pos.CENTER);
    contextBox.getChildren().addAll(context, contextGrid);

    var clearButton = new Button("Clear");
    clearButton.setOnAction(e -> clearData());
    var addButton = new Button("Add Data");
    addButton.setOnAction(e -> addData());

    var vBox1 = new VBox(5);
    vBox1.setAlignment(Pos.CENTER);
    vBox1.setMaxHeight(programWindow.getHeight()/8.0);
    vBox1.getChildren().addAll(sDate, startDate, eDate, endDate);

    var vBox2 = new VBox(5);
    vBox2.setAlignment(Pos.CENTER);
    vBox2.getChildren().addAll(genderBox, ageBox, incomeBox, contextBox);

    var hBox7 = new HBox(10);
    hBox7.setAlignment(Pos.CENTER);
    hBox7.getChildren().addAll(clearButton, addButton);

    var vBox3 = new VBox(5);
    vBox3.setAlignment(Pos.CENTER);
    vBox3.setMaxHeight(programWindow.getHeight()/1.1);
    vBox3.getChildren().addAll(vBox1, vBox2, hBox7);
    vBox3.getStyleClass().add("screen");

    var filterScroll = new ScrollPane();
    filterScroll.setMinWidth(programWindow.getWidth()/3.2);
    filterScroll.setContent(vBox3);

    screen.setLeft(filterScroll);

    exportChartsButton = new Button("Export Charts");
    exportChartsButton.getStyleClass().add("button");

    exportDataButton = new Button("Export Data");
    exportDataButton.getStyleClass().add("button");

    var hBox2 = new HBox(10);
    hBox2.setAlignment(Pos.CENTER);
    hBox2.getChildren().addAll(exportChartsButton, exportDataButton);

    var pane = new VBox(10);
    pane.getChildren().addAll(graphPane, hBox2);

    screen.setLeft(filterScroll);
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
    for (ArrayList<Filter> filters : allFilters) {
      ArrayList<Pair<String, Double>> values = getValues(timeBox.getValue(), filters);

      XYChart.Series<String, Number> series = new XYChart.Series<>();

      for (Pair<String, Double> pair : values) {
        series.getData().add(new XYChart.Data<>(pair.getKey(), pair.getValue()));
      }
      graph.getData().add(series);
    }
  }

  private ArrayList<Pair<String, Double>> getValues(String timeGranularity, ArrayList<Filter> filters) {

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

  private void addData() {

    ArrayList<Filter> filters = new ArrayList<>();

    // add filters

    if (startDate.getValue() != null) {
      filters.add(new Filter("date_start", startDate.getValue().toString()));
    }

    if (endDate.getValue() != null) {
      filters.add(new Filter("date_end", endDate.getValue().toString()));
    }

    for (CheckBox checkBox : genderCheckBoxes) {
      if (checkBox.isSelected()) {
        filters.add(new Filter("gender", checkBox.getText()));
      }
    }

    for (CheckBox checkBox : ageCheckBoxes) {
      if (checkBox.isSelected()) {
        filters.add(new Filter("age", checkBox.getText()));
      }
    }

    for (CheckBox checkBox : incomeCheckBoxes) {
      if (checkBox.isSelected()) {
        filters.add(new Filter("income", checkBox.getText()));
      }
    }

    for (CheckBox checkBox : contextCheckBoxes) {
      if (checkBox.isSelected()) {
        filters.add(new Filter("context", checkBox.getText()));
      }
    }

    allFilters.add(filters);
    String timeGranularity = timeBox.getValue();

    ArrayList<Pair<String, Double>> values = getValues(timeGranularity, filters);

    XYChart.Series<String, Number> series = new XYChart.Series<>();

    for (Pair<String, Double> pair : values) {
      series.getData().add(new XYChart.Data<>(pair.getKey(), pair.getValue()));
    }
    graph.getData().add(series);
  }

  private void clearData() {
    allFilters.clear();
    updateGraph();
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

    var values = controller.getDataPerDayOfTheWeek(metricToGet, new ArrayList<>(), campaignId);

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

      for (ArrayList<Filter> filters : allFilters) {
        ArrayList<Pair<String, Double>> values = getValues(timeBox.getValue(), filters);

        XYChart.Series<String, Number> series = new XYChart.Series<>();

        for (Pair<String, Double> pair : values) {
          series.getData().add(new XYChart.Data<>(pair.getKey(), pair.getValue()));
        }
        graph.getData().add(series);
      }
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
