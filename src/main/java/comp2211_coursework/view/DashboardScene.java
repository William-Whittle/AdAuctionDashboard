package comp2211_coursework.view;


import comp2211_coursework.Controller;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import comp2211_coursework.DashboardController;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DashboardScene extends BaseScene{

	private static final Logger logger = LogManager.getLogger(DashboardScene.class);
	private final DashboardController dashboardController;

	private Button returnButton, chartPageButton, settingsButton, saveButton, importButton;

	private TextField startDate, endDate;

	private ComboBox<String> gender;

	private ToggleButton age1, age2, age3, age4, age5, age6, context1, context2, context3, context4, context5, context6;

	private ToggleGroup ageGroup, contextGroup;

	private final List<String> metricNames = List.of(
		"Impressions", "Clicks", "Uniques",
		"Bounces", "Conversions", "Total Cost",
		"CTR", "CPA", "CPC", "CPM", "Bounce Rate"
	);

	private final Map<String, VBox> metricBoxes = new HashMap<>();

	private Controller controller;

	private boolean admin;

	private String username;

	public DashboardScene(ProgramWindow pWindow, boolean admin, String username) {
		super(pWindow);
		this.admin = admin;
		this.username = username;
		controller = new Controller();
		dashboardController = new DashboardController();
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

		root = new ScalarPane(programWindow.getWidth(), programWindow.getHeight());

		//Can fix resizing issue by setting max width and height of components relative to screen size

		var screen = new BorderPane();
		screen.setMaxWidth(programWindow.getWidth());
		screen.setMaxHeight(programWindow.getHeight());
		screen.getStyleClass().add("Dashboard");
		root.getChildren().add(screen);

		var title = new Label("Campaign Overview");
		title.getStyleClass().add("title");

		returnButton = new Button("X");
		returnButton.getStyleClass().add("button");

		Image image = new Image("/Images/Cog.jpg");
		ImageView imageView = new ImageView(image);
		imageView.setFitWidth(programWindow.getWidth()/17.0);
		imageView.setFitHeight(programWindow.getHeight()/17.0);
		imageView.setPreserveRatio(true);

		settingsButton = new Button();
		settingsButton.setGraphic(imageView);
		settingsButton.getStyleClass().add("button");

		var hBox = new HBox(10);
		hBox.setAlignment(Pos.TOP_RIGHT);
		hBox.getChildren().addAll(settingsButton, returnButton);

		//var hBoxTitle = new HBox(70);
		//hBoxTitle.setAlignment(Pos.CENTER);
		//hBoxTitle.getChildren().addAll(title, hBox);

		var screenTop = new BorderPane();
		screenTop.setCenter(title);
		screenTop.setRight(hBox);

		ScrollPane scrollPane = createScrollableGrid();

		//screen.setTop(screenTop);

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
		mainVBox.getChildren().addAll(screenTop, toolBar, scrollPane);

		screen.setCenter(mainVBox);

		//----- SideBar ------------------

		var filters = new Label("Filters:");
		filters.getStyleClass().add("title");

		var sDate = new Label("Start Date:");
		sDate.getStyleClass().add("label");

		startDate = new TextField();
		startDate.setPromptText("");
		startDate.setMaxWidth(programWindow.getWidth()/5.0);
		startDate.getStyleClass().add("text-field");

		var eDate = new Label("End Date");
		eDate.getStyleClass().add("label");

		endDate = new TextField();
		endDate.setPromptText("");
		endDate.setMaxWidth(programWindow.getWidth()/5.0);
		endDate.getStyleClass().add("text-field");

		var gen = new Label("Gender");
		gen.getStyleClass().add("label");

		gender = new ComboBox<>();
		gender.getItems().addAll("Male", "Female");
		gender.setValue("Male");

		var age = new Label("label");
		age.getStyleClass().add("label");

		ageGroup = new ToggleGroup();

		age1 = new ToggleButton("<25");
		age1.setToggleGroup(ageGroup);
		age1.getStyleClass().add("button");

		age2 = new ToggleButton("25-34");
		age2.setToggleGroup(ageGroup);
		age2.getStyleClass().add("button");

		age3 = new ToggleButton("35-44");
		age3.setToggleGroup(ageGroup);
		age3.getStyleClass().add("button");

		age4 = new ToggleButton("45-54");
		age4.setToggleGroup(ageGroup);
		age4.getStyleClass().add("button");

		age5 = new ToggleButton("55-64");
		age5.setToggleGroup(ageGroup);
		age5.getStyleClass().add("button");

		age6 = new ToggleButton(">65");
		age6.setToggleGroup(ageGroup);
		age6.getStyleClass().add("button");

		var hBox1 = new HBox(5);
		hBox1.setAlignment(Pos.CENTER);
		hBox1.getChildren().addAll(age1, age2);

		var hBox2 = new HBox(5);
		hBox2.setAlignment(Pos.CENTER);
		hBox2.getChildren().addAll(age3, age4);

		var hBox3 = new HBox(5);
		hBox3.setAlignment(Pos.CENTER);
		hBox3.getChildren().addAll(age5, age6);

		var vBox = new VBox(5);
		vBox.setAlignment(Pos.CENTER);
		vBox.getChildren().addAll(hBox1, hBox2, hBox3);

		var context = new Label("Context:");
		context.getStyleClass().add("label");

		contextGroup = new ToggleGroup();

		context1 = new ToggleButton("News");
		context1.setToggleGroup(contextGroup);
		context1.getStyleClass().add("button");

		context2 = new ToggleButton("Shopping");
		context2.setToggleGroup(contextGroup);
		context2.getStyleClass().add("button");

		context3 = new ToggleButton("Social Media");
		context3.setToggleGroup(contextGroup);
		context3.getStyleClass().add("button");

		context4 = new ToggleButton("Blog");
		context4.setToggleGroup(contextGroup);
		context4.getStyleClass().add("button");

		context5 = new ToggleButton("Hobbies");
		context5.setToggleGroup(contextGroup);
		context5.getStyleClass().add("button");

		context6 = new ToggleButton("Travel");
		context6.setToggleGroup(contextGroup);
		context6.getStyleClass().add("button");

		var hBox4 = new HBox(5);
		hBox4.setAlignment(Pos.CENTER);
		hBox4.getChildren().addAll(context1, context2);

		var hBox5 = new HBox(5);
		hBox5.setAlignment(Pos.CENTER);
		hBox5.getChildren().addAll(context3, context4);

		var hBox6 = new HBox(5);
		hBox6.setAlignment(Pos.CENTER);
		hBox6.getChildren().addAll(context5, context6);

		var vBox2 = new VBox(5);
		vBox2.setAlignment(Pos.CENTER);
		vBox2.getChildren().addAll(hBox4, hBox5, hBox6);

		var other = new Label("Other:");
		other.getStyleClass().add("label");

		saveButton = new Button("Save");
		saveButton.getStyleClass().add("button");

		importButton = new Button("Import");
		importButton.getStyleClass().add("button");

		var hBox7 = new HBox(10);
		hBox7.setAlignment(Pos.CENTER);
		hBox7.getChildren().addAll(saveButton, importButton);

		var vBox3 = new VBox(5);
		vBox3.setAlignment(Pos.CENTER);
		vBox3.setMaxHeight(programWindow.getHeight()/10.0);
		vBox3.getChildren().addAll(sDate, startDate, eDate, endDate);

		var vBox4 = new VBox(5);
		vBox4.setAlignment(Pos.CENTER);
		vBox4.getChildren().addAll(gen, gender);

		var vBox5 = new VBox(5);
		vBox5.setAlignment(Pos.CENTER);
		vBox5.getChildren().addAll(age, vBox);

		var vBox6 = new VBox(5);
		vBox6.setAlignment(Pos.CENTER);
		vBox6.getChildren().addAll(context, vBox2);

		var vBox7 = new VBox(15);
		vBox7.setAlignment(Pos.CENTER);
		vBox7.setMaxHeight(programWindow.getHeight()/1.1);
		vBox7.getChildren().addAll(filters, vBox3, vBox4, vBox5, vBox6, other, hBox7);

		var filterScroll = new ScrollPane();
		filterScroll.setMinWidth(programWindow.getWidth()/3.2);
		filterScroll.setContent(vBox7);

		screen.setLeft(filterScroll);

		//--------------------------------

		initialise();
	}

	@Override
	public void initialise() {
		logger.info("Initialising " + this.getClass().getName());
		updateMetrics();
		returnButton.setOnAction(event -> programWindow.startScene(admin));
		chartPageButton.setOnAction(event -> programWindow.chartScene(admin, username));
		settingsButton.setOnAction(event -> programWindow.settingsScene(admin, username));
		saveButton.setOnAction(event -> {
			String selectedGender = gender.getValue();
			String selectedAge = "";
			if(ageGroup.getSelectedToggle() != null) {
				selectedAge = ((ToggleButton) ageGroup.getSelectedToggle()).getText();
			}
			String selectedContext = "";
			if(contextGroup.getSelectedToggle() != null) {
				selectedContext = ((ToggleButton) contextGroup.getSelectedToggle()).getText();
			}

			String startDateText = startDate.getText();
			String endDateText = endDate.getText();

			String config = "Gender: " + selectedGender +
							", Age: " + selectedAge +
							", Context: " + selectedContext +
							", Start Date: " + startDateText +
							", End Date: " + endDateText;

			boolean saved = dashboardController.saveFilterConfiguration(config);
			if (saved) {
				logger.info("Filter configuration has been saved Successfully");
			} else {
				logger.warn("Failed to save filter configuration");
			}
		});

		importButton.setOnAction(event -> {
			FileChooser fileChooser = new FileChooser();
			fileChooser.setTitle("Choose a file to import");

			fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));

			String osName = System.getProperty("os.name").toLowerCase();
			if (osName.contains("win")) {
				//for windows
				File[] roots = File.listRoots();
				if (roots != null && roots.length > 0) {
					fileChooser.setInitialDirectory(roots[0]);
				}
			} else {
				// others use this
				fileChooser.setInitialDirectory(new File("/"));
			}

			fileChooser.getExtensionFilters().addAll(
					new FileChooser.ExtensionFilter("CSV Files", "*.csv"),
					new FileChooser.ExtensionFilter("All Files", "*.*")
			);
			File selectedFile = fileChooser.showOpenDialog(programWindow.getStage());
			String path = selectedFile.getAbsolutePath();
			if (selectedFile != null) {
				logger.info("Imported file: " + selectedFile.getAbsolutePath());
				String fileName = selectedFile.getName().toLowerCase();
				if (fileName.equals("impression_log.csv")) {
					dashboardController.parseImpression(path);
				} else if (fileName.equals("click_log.csv")) {
					dashboardController.parseClick(path);
				} else if (fileName.equals("server_logs.csv")) {
					dashboardController.parseServer(path);
				} else {
					logger.warn("Selected file does not match any expected log files.");
				}
			} else {
				logger.warn("File selection cancelled.");
			}
		});
	}
}
