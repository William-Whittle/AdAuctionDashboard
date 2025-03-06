package comp2211_coursework.view;


import comp2211_coursework.Controller;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DashboardScene extends BaseScene{

	private static final Logger logger = LogManager.getLogger(DashboardScene.class);

	private Button returnButton, chartPageButton, settingsButton;

	private final List<String> metricNames = List.of(
		"Impressions", "Clicks", "Uniques",
		"Bounces", "Conversions", "Total Cost",
		"CTR", "CPA", "CPC", "CPM", "Bounce Rate"
	);

	private final Map<String, VBox> metricBoxes = new HashMap<>();

	private Controller controller;

	public DashboardScene(ProgramWindow pWindow) {
		super(pWindow);
		controller = new Controller();
		logger.info("Setting up page");
	}

	//make the scrollable grid for the dashboard
	private ScrollPane createScrollableGrid() {
		GridPane grid = new GridPane();
		grid.setPadding(new Insets(10));
		grid.setHgap(10); // Horizontal gap between boxes
		grid.setVgap(10); // Vertical gap between rows

		int numCols = 3;
		int numRows = 4;

		int metricIndex = 0;
		for (int row = 0; row < numRows; row++) {
			for (int col = 0; col < numCols; col++) {
				if (metricIndex < metricNames.size()) {
					String metricName = metricNames.get(metricIndex);
					VBox box = createBox(metricName);
					grid.add(box, col, row);

					// Store reference for later access
					metricBoxes.put(metricName, box);

					metricIndex++;
				}
			}
		}

		ScrollPane scrollPane = new ScrollPane();
		scrollPane.setContent(grid);
		scrollPane.setFitToWidth(true);
		scrollPane.setPannable(true);

		return scrollPane;
	}

	private VBox createBox(String metricName) {
		VBox box = new VBox();
		box.setPadding(new Insets(10));
		box.setSpacing(5);
		box.setPrefSize(200, 100);
		box.getStyleClass().add("grid-box");

		Label titleLabel = new Label(metricName);
		titleLabel.getStyleClass().add("metric-title");

		Label valueLabel = new Label("0");
		valueLabel.getStyleClass().add("metric-value");

		box.getChildren().addAll(titleLabel, valueLabel);

		box.setOnMouseClicked(event -> {
			logger.info("Clicked on: " + metricName);
		});

		return box;
	}

	public VBox getMetricBox(String metricName) {
		return metricBoxes.get(metricName);
	}

	public void updateMetricVal(String metricName, String newValue) {
		VBox box = getMetricBox(metricName);
		if (box != null) {
			for (var node : box.getChildren()) {
				if (node instanceof Label label && label.getStyleClass().contains("metric-value")){
					label.setText(newValue);
					logger.info("Updated " + metricName + " to " + newValue);
					return;
				}
			}
		} else {
			logger.warn("Metric box for " + metricName + " not found!");
		}
	}

	public void updateMetrics() {
		updateMetricVal("Impressions", String.valueOf(controller.getImpressions()));
		updateMetricVal("Clicks", String.valueOf(controller.getClicks()));
		updateMetricVal("Uniques", String.valueOf(controller.getClicks()));
		updateMetricVal("Bounces", String.valueOf(controller.getBouncesByPage()));
		updateMetricVal("Conversions", String.valueOf(controller.getConversions()));
		updateMetricVal("Total Cost", String.valueOf(controller.getCost()));
		updateMetricVal("CTR", String.valueOf(controller.getCTR()));
		updateMetricVal("CPA", String.valueOf(controller.getCPA()));
		updateMetricVal("CPC", String.valueOf(controller.getCPC()));
		updateMetricVal("CPM", String.valueOf(controller.getCPM()));
		updateMetricVal("Bounce Rate", String.valueOf(controller.getBounceRateByPage()));
	}

	@Override
	public void build() {
		logger.info("Building " + this.getClass().getName());

		root = new StackPane();

		var screen = new BorderPane();
		screen.setMaxWidth(640);
		screen.setMaxHeight(480);
		screen.getStyleClass().add("Dashboard");
		root.getChildren().add(screen);

		var title = new Label("Campaign Overview");
		title.getStyleClass().add("title");

		returnButton = new Button("X");
		returnButton.getStyleClass().add("button");

		Image image = new Image("/Images/Cog.jpg");
		ImageView imageView = new ImageView(image);
		imageView.setFitWidth(20);
		imageView.setFitHeight(20);
		imageView.setPreserveRatio(true);

		settingsButton = new Button();
		settingsButton.setGraphic(imageView);
		settingsButton.getStyleClass().add("button");

		var hBox = new HBox(10);
		hBox.getChildren().addAll(settingsButton, returnButton);

		var screenTop = new BorderPane();
		screenTop.setCenter(title);
		screenTop.setRight(hBox);

		ScrollPane scrollPane = createScrollableGrid();

		screen.setTop(screenTop);

		var toolBar = new HBox();

		//Dropdown menu for period
		Label periodLabel = new Label("Period:");
		var periodDropdown = new ComboBox<>();
		periodDropdown.getItems().addAll("Years", "Months", "Weeks", "Days", "Hours", "Minutes", "Seconds");
		periodDropdown.setValue("Days"); // Default selection

		HBox dropdownContainer = new HBox(10, periodLabel, periodDropdown); // Spacing of 10px
		dropdownContainer.setPadding(new Insets(10));
		toolBar.getChildren().add(dropdownContainer);

		//Chart page button
		chartPageButton = new Button("View Chart Page");
		chartPageButton.getStyleClass().add("button");
		toolBar.getChildren().add(chartPageButton);

		toolBar.setAlignment(Pos.CENTER);

		var mainVBox = new VBox();
		mainVBox.getChildren().addAll(toolBar, scrollPane);

		screen.setCenter(mainVBox);

		initialise();
	}

	@Override
	public void initialise() {
		logger.info("Initialising " + this.getClass().getName());
		updateMetrics();
		returnButton.setOnAction(event -> programWindow.startScene());
		chartPageButton.setOnAction(event -> programWindow.chartScene());
		settingsButton.setOnAction(event -> programWindow.settingsScene());
	}
}
