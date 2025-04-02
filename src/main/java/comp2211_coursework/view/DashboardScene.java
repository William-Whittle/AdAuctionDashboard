package comp2211_coursework.view;


import comp2211_coursework.Controller;

import comp2211_coursework.model.Filter;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import comp2211_coursework.DashboardController;
import comp2211_coursework.util.EmailSender;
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

	private Button returnButton, chartPageButton, settingsButton, saveButton, importButton, applyFiltersButton;;

	private TextField startDate, endDate;

	private ComboBox<String> periodDropdown, genderDropdown, ageDropdown, incomeDropdown, contextDropdown;

	private final List<String> metricNames = List.of(
		"Impressions", "Clicks", "Uniques",
		"Bounces", "Conversions", "Total Cost",
		"CTR", "CPA", "CPC", "CPM", "Bounce Rate"
	);

	private final Map<String, MetricCard> metricCards = new HashMap<>();

	private Controller controller;

	private boolean admin;

	private String username, bounce;

	public DashboardScene(ProgramWindow pWindow, boolean admin, String username, String bounce) {
		super(pWindow);
		logger.info("Initiating dashboard scene");
		this.admin = admin;
		this.username = username;
		this.bounce = bounce;

		controller = new Controller();
		logger.info("Initiating controller");

		dashboardController = new DashboardController();
		logger.info("Initiating dashboard controller");

		periodDropdown = new ComboBox<>();
		periodDropdown.setValue("All");

		logger.info("Setting up page");
	}

	//make the scrollable grid for the dashboard
	private ScrollPane createScrollableGrid() {
		GridPane grid = new GridPane();
		grid.setPadding(new Insets(10));
		grid.setHgap(10); // Horizontal gap between boxes
		grid.setVgap(10); // Vertical gap between rows

		var cardSize = programWindow.getWidth() / 5 - 25;

		int numCols = 3;
		int numRows = 4;

		int metricIndex = 0;
		for (int row = 0; row < numRows; row++) {
			for (int col = 0; col < numCols; col++) {
				if (metricIndex < metricNames.size()) {
					String metricName = metricNames.get(metricIndex);
					MetricCard card = new MetricCard(cardSize , metricName);
					card.setOnMouseClicked(e -> {programWindow.loadScene(new ChartScene(programWindow, admin, username, bounce, controller, metricName, this));}); // open related graph

					grid.add(card, col, row);

					// Store reference for later access
					metricCards.put(metricName, card);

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

	public MetricCard getMetricCard(String metricName) {
		return metricCards.get(metricName);
	}

	public void updateMetricVal(String metricName, String newValue) {
		var card = getMetricCard(metricName);
		if (card != null) {
			card.setValue(newValue);
			logger.info("Updated " + metricName + " to " + newValue);

		} else {
			logger.warn("Metric card for " + metricName + " not found!");
		}
	}

	public void updateMetrics() {
		ArrayList<Filter> filters = new ArrayList<>();
		if (!startDate.getText().isEmpty()) {
			filters.add(new Filter("date_start", startDate.getText()));
		}
		if (!endDate.getText().isEmpty()) {
			filters.add(new Filter("date_end", endDate.getText()));
		}
		if (!genderDropdown.getValue().equals("None")) {
			filters.add(new Filter("gender", genderDropdown.getValue()));
		}
		if (!ageDropdown.getValue().equals("None")) {
			filters.add(new Filter("age", ageDropdown.getValue()));
		}
		if (!incomeDropdown.getValue().equals("None")) {
			filters.add(new Filter("income", incomeDropdown.getValue()));
		}
		if (!contextDropdown.getValue().equals("None")) {
			filters.add(new Filter("context", contextDropdown.getValue()));
		}

		String timeGranularity = periodDropdown.getValue();

		updateMetricVal("Impressions", String.valueOf(controller.getImpressions(timeGranularity, filters)));
		logger.info("Updating Impressions");
		updateMetricVal("Clicks", String.valueOf(controller.getClicks(timeGranularity, filters)));
		logger.info("Updating Clicks");
		updateMetricVal("Uniques", String.valueOf(controller.getClicks(timeGranularity, filters)));
		logger.info("Updating Uniques");
		updateMetricVal("Bounces", String.valueOf(controller.getBouncesByPage(timeGranularity, filters)));
		logger.info("Updating Bounce");
		updateMetricVal("Conversions", String.valueOf(controller.getConversions(timeGranularity, filters)));
		logger.info("Updating Conversions");
		updateMetricVal("Total Cost", String.valueOf(Math.round(controller.getCost(timeGranularity, filters) * 1000.0) / 1000.0));
		logger.info("Updating Cost");
		updateMetricVal("CTR", String.valueOf(Math.round(controller.getCTR(timeGranularity, filters) * 1000.0) / 1000.0));
		logger.info("Updating CTR");
		updateMetricVal("CPA", String.valueOf(Math.round(controller.getCPA(timeGranularity, filters) * 1000.0) / 1000.0));
		logger.info("Updating CPA");
		updateMetricVal("CPC", String.valueOf(Math.round(controller.getCPC(timeGranularity, filters) * 1000.0) / 1000.0));
		logger.info("Updating CPC");
		updateMetricVal("CPM", String.valueOf(Math.round(controller.getCPM(timeGranularity, filters) * 1000.0) / 1000.0));
		logger.info("Updating CPM");
		if (bounce.equals("page")) {
			updateMetricVal("Bounce Rate", String.valueOf(Math.round(controller.getBounceRateByPage(timeGranularity, filters) * 1000.0) / 1000.0));
		}
		else {
			updateMetricVal("Bounce Rate", String.valueOf(Math.round(controller.getBounceRateByTime(timeGranularity, filters) * 1000.0) / 1000.0));
		}
		logger.info("Bounce Rate");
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
		periodDropdown.setValue("All"); // Default selection
		periodDropdown.getItems().addAll("All", "Years", "Months", "Weeks", "Days");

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

		var gen = new Label("Gender:");
		gen.getStyleClass().add("label");

		genderDropdown = new ComboBox<>();
		genderDropdown.getItems().addAll("Male", "Female");
		genderDropdown.setValue("Male");

		var age = new Label("Age:");
		age.getStyleClass().add("label");

		var context = new Label("Context:");
		context.getStyleClass().add("label");

		var other = new Label("Other:");
		other.getStyleClass().add("label");

		saveButton = new Button("Save");
		saveButton.getStyleClass().add("button");

		importButton = new Button("Import");
		importButton.getStyleClass().add("button");

		var vBox4 = new VBox(5);
		vBox4.setAlignment(Pos.CENTER);
		vBox4.getChildren().addAll(gen, genderDropdown);

		startDate = new TextField();
		startDate.setPromptText("");
		startDate.setMaxWidth(programWindow.getWidth()/5.0);
		startDate.getStyleClass().add("text-field");

		endDate = new TextField();
		endDate.setPromptText("");
		endDate.setMaxWidth(programWindow.getWidth()/5.0);
		endDate.getStyleClass().add("text-field");

		genderDropdown = new ComboBox<>();
		genderDropdown.getItems().addAll("None", "Male", "Female");
		genderDropdown.setValue("None");

		var genderBox = new VBox(5);
		genderBox.setAlignment(Pos.CENTER);
		genderBox.getChildren().addAll(gen, genderDropdown);

		ageDropdown = new ComboBox<>();
		ageDropdown.getItems().addAll("None", "<25", "25-34", "35-44", "45-54", "55-64", ">65");
		ageDropdown.setValue("None");

		var ageBox = new VBox(5);
		ageBox.setAlignment(Pos.CENTER);
		ageBox.getChildren().addAll(age, ageDropdown);

		var income = new Label("Income");
		income.getStyleClass().add("label");

		incomeDropdown = new ComboBox<>();
		incomeDropdown.getItems().addAll("None", "Low", "Medium", "High");
		incomeDropdown.setValue("None");

		var incomeBox = new VBox(5);
		incomeBox.setAlignment(Pos.CENTER);
		incomeBox.getChildren().addAll(income, incomeDropdown);

		contextDropdown = new ComboBox<>();
		contextDropdown.getItems().addAll("None", "News", "Shopping", "Social Media", "Blog", "Hobbies", "Travel");
		contextDropdown.setValue("None");

		var contextBox = new VBox(5);
		contextBox.setAlignment(Pos.CENTER);
		contextBox.getChildren().addAll(context, contextDropdown);

		saveButton = new Button("Save");
		saveButton.getStyleClass().add("button");

		applyFiltersButton = new Button("Apply");
		applyFiltersButton.getStyleClass().add("button");

		var hBox1 = new HBox(5);
		hBox1.setAlignment(Pos.CENTER);
		hBox1.getChildren().addAll(applyFiltersButton, saveButton);

		var vBox1 = new VBox(5);
		vBox1.setAlignment(Pos.CENTER);
		vBox1.setMaxHeight(programWindow.getHeight()/8.0);
		vBox1.getChildren().addAll(sDate, startDate, eDate, endDate);

		var vBox2 = new VBox(5);
		vBox2.setAlignment(Pos.CENTER);
		vBox2.getChildren().addAll(genderBox, ageBox, incomeBox, contextBox);

		var hBox7 = new HBox(10);
		hBox7.setAlignment(Pos.CENTER);
		hBox7.getChildren().addAll(saveButton, importButton, applyFiltersButton);

		var vBox3 = new VBox(5);
		vBox3.setAlignment(Pos.CENTER);
		vBox3.setMaxHeight(programWindow.getHeight()/1.1);
		vBox3.getChildren().addAll(vBox1, vBox2, hBox7);

		var filterScroll = new ScrollPane();
		filterScroll.setMinWidth(programWindow.getWidth()/3.2);
		filterScroll.setContent(vBox3);

		screen.setLeft(filterScroll);

		//--------------------------------

		initialise();
	}

	@Override
	public void initialise() {
		logger.info("Initialising " + this.getClass().getName());
		updateMetrics();
		returnButton.setOnAction(event -> programWindow.startScene(admin));
		settingsButton.setOnAction(event -> programWindow.settingsScene(admin, username, bounce));
		saveButton.setOnAction(event -> {

			String selectedGender = genderDropdown.getValue();

			String selectedAge = ageDropdown.getValue();

			String selectedIncome = incomeDropdown.getValue();

			String selectedContext = contextDropdown.getValue();


			String startDateText = startDate.getText();
			String endDateText = endDate.getText();

			String config = "Gender: "       + selectedGender +
					", Age: "        + selectedAge +
					", Income: "     + selectedIncome +
					", Context: "    + selectedContext +
					", Start Date: " + startDateText +
					", End Date: "   + endDateText;

			boolean saved = dashboardController.saveFilterConfiguration(config);
			if (saved) {
				logger.info("Filter configuration has been saved Successfully");
			} else {
				logger.warn("Failed to save filter configuration");
			}
		});
		applyFiltersButton.setOnAction(event -> {
			updateMetrics();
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
					new FileChooser.ExtensionFilter("CSV Files", ".csv"),
					new FileChooser.ExtensionFilter("All Files", ".*")
			);

			File selectedFile = fileChooser.showOpenDialog(programWindow.getStage());
			if (selectedFile != null) {
				EmailSender.sendEmailWithTemplate("ai4g23@soton.ac.uk", "import", "User");
				logger.info("Imported file: " + selectedFile.getAbsolutePath());
			} else {
				logger.warn("File selection cancelled.");
			}
		});
	}
}
