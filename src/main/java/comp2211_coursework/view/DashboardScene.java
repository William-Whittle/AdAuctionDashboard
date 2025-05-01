package comp2211_coursework.view;


import comp2211_coursework.Controller;

import comp2211_coursework.model.Filter;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import comp2211_coursework.DashboardController;
import comp2211_coursework.util.EmailSender;
import comp2211_coursework.util.Session;
import comp2211_coursework.util.SessionHandler;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.util.converter.LocalDateStringConverter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DashboardScene extends BaseScene{

	private static final Logger logger = LogManager.getLogger(DashboardScene.class);
	private final DashboardController dashboardController;

	private Button returnButton, settingsButton, saveButton, importButton, applyFiltersButton;;

	private DatePicker startDate, endDate;

	private ComboBox<String> periodDropdown, campaignDropdown;

	private ArrayList<CheckBox> genderCheckBoxes, ageCheckBoxes, incomeCheckBoxes, contextCheckBoxes;

	private final List<String> metricNames = List.of(
		"Impressions", "Clicks", "Uniques",
		"Bounces", "Conversions", "Total Cost",
		"CTR", "CPA", "CPC", "CPM", "Bounce Rate"
	);

	private final Map<String, MetricCard> metricCards = new HashMap<>();

	private HashMap<String, Integer> campaigns;

	private Controller controller;

	private boolean admin;

	private String username, bounce;
	private final Session session;
	private ArrayList<Filter> filters;

	public DashboardScene(ProgramWindow pWindow, Session session, String bounce) {
		super(pWindow);
		logger.info("Initiating dashboard scene");
		this.session = session;
		this.bounce = bounce;
		this.admin = session.getUser().getPermissionLevel().equals("admin");
		this.username = session.getUsername();

		controller = new Controller();
		logger.info("Initiating controller");

		dashboardController = new DashboardController();
		logger.info("Initiating dashboard controller");

		periodDropdown = new ComboBox<>();
		periodDropdown.setValue("All");

		filters = new ArrayList<>();

		logger.info("Setting up page");
	}

	//make the scrollable grid for the dashboard
	private ScrollPane createScrollableGrid() {
		GridPane grid = new GridPane();
		grid.setPadding(new Insets(10));
		grid.setHgap(10); // Horizontal gap between boxes
		grid.setVgap(10); // Vertical gap between rows
		grid.getStyleClass().add("screen");

		var cardSize = programWindow.getWidth() / 5 - 25;

		int numCols = 3;
		int numRows = 4;

		int metricIndex = 0;
		for (int row = 0; row < numRows; row++) {
			for (int col = 0; col < numCols; col++) {
				if (metricIndex < metricNames.size()) {
					String metricName = metricNames.get(metricIndex);
					MetricCard card = new MetricCard(cardSize , metricName);
					card.setOnMouseClicked(e -> {if (!campaignDropdown.getValue().equals("Select Campaign")) {programWindow.loadScene(new ChartScene(programWindow, session, bounce, controller, metricName, this, campaigns.get(campaignDropdown.getValue()), filters));}}); // open related graph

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

	public void updateCampaigns() {
		campaigns = controller.getCampaigns();
		campaignDropdown.getItems().clear();
		campaignDropdown.getItems().addAll(campaigns.keySet());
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
		filters.clear();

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

		String timeGranularity = periodDropdown.getValue();
		if (campaignDropdown.getValue().equals("Select Campaign")) {
			updateMetricVal("Impressions", "-");
			updateMetricVal("Clicks", "-");
			updateMetricVal("Uniques", "-");
			updateMetricVal("Conversions", "-");
			updateMetricVal("Total Cost", "-");
			updateMetricVal("CTR", "-");
			updateMetricVal("CPA", "-");
			updateMetricVal("CPC", "-");
			updateMetricVal("CPM", "-");
			updateMetricVal("Bounce Rate", "-");
			updateMetricVal("Bounces", "-");
		} else {
			Integer campaignId = campaigns.get(campaignDropdown.getValue());
			updateMetricVal("Impressions", String.valueOf(controller.getImpressions(timeGranularity, filters, campaignId)));
			logger.info("Updating Impressions");
			updateMetricVal("Clicks", String.valueOf(controller.getClicks(timeGranularity, filters, campaignId)));
			logger.info("Updating Clicks");
			updateMetricVal("Uniques", String.valueOf(controller.getUniques(timeGranularity, filters, campaignId)));
			logger.info("Updating Uniques");
			updateMetricVal("Conversions", String.valueOf(controller.getConversions(timeGranularity, filters, campaignId)));
			logger.info("Updating Conversions");
			updateMetricVal("Total Cost", String.valueOf(Math.round(controller.getCost(timeGranularity, filters, campaignId) * 1000.0) / 1000.0));
			logger.info("Updating Cost");
			updateMetricVal("CTR", String.valueOf(Math.round(controller.getCTR(timeGranularity, filters, campaignId) * 1000.0) / 1000.0));
			logger.info("Updating CTR");
			updateMetricVal("CPA", String.valueOf(Math.round(controller.getCPA(timeGranularity, filters, campaignId) * 1000.0) / 1000.0));
			logger.info("Updating CPA");
			updateMetricVal("CPC", String.valueOf(Math.round(controller.getCPC(timeGranularity, filters, campaignId) * 1000.0) / 1000.0));
			logger.info("Updating CPC");
			updateMetricVal("CPM", String.valueOf(Math.round(controller.getCPM(timeGranularity, filters, campaignId) * 1000.0) / 1000.0));
			logger.info("Updating CPM");
			if (bounce.equals("page")) {
				updateMetricVal("Bounce Rate", String.valueOf(Math.round(controller.getBounceRateByPage(timeGranularity, filters, campaignId) * 1000.0) / 1000.0));
				updateMetricVal("Bounces", String.valueOf(controller.getBouncesByPage(timeGranularity, filters, campaignId)));
			}
			else {
				updateMetricVal("Bounce Rate", String.valueOf(Math.round(controller.getBounceRateByTime(timeGranularity, filters, campaignId) * 1000.0) / 1000.0));
				updateMetricVal("Bounces", String.valueOf(controller.getBouncesByTime(timeGranularity, filters, campaignId)));
			}
			logger.info("Bounce Rate");
			logger.info("Updating Bounce");
		}
	}
	private String getSelectedItems(ArrayList<CheckBox> checkBoxes) {
		ArrayList<String> selected = new ArrayList<>();
		for (CheckBox box : checkBoxes) {
			if (box.isSelected()) {
				selected.add(box.getText());
			}
		}
		return selected.isEmpty() ? "None" : String.join(" | ", selected);
	}
	private void applySavedConfig(String savedConfig){
		String[] parts = savedConfig.split(", ");
		for (String part : parts) {
			String[] keyValue = part.split(": ");
			if(keyValue.length < 2) continue;
			String key = keyValue[0].trim();
			String value = keyValue[1].trim();

			switch (key) {
				case "Gender":
					for (CheckBox cb : genderCheckBoxes) {
						cb.setSelected(value.contains(cb.getText()));
					}
					break;
				case "Age":
					for (CheckBox cb : ageCheckBoxes) {
						cb.setSelected(value.contains(cb.getText()));
					}
					break;
				case "Income":
					for (CheckBox cb : incomeCheckBoxes) {
						cb.setSelected(value.contains(cb.getText()));
					}
					break;
				case "Context":
					for (CheckBox cb : contextCheckBoxes) {
						cb.setSelected(value.contains(cb.getText()));
					}
					break;
				case "Start Date":
					if (!value.equals("n/a")) startDate.setValue(LocalDate.parse(value));
					break;
				case "End Date":
					if (!value.equals("n/a")) endDate.setValue(LocalDate.parse(value));
					break;
			}
		}
	}

	@Override
	public void build() {
		logger.info("Building " + this.getClass().getName());

		root = new ScalarPane(programWindow.getWidth(), programWindow.getHeight());

		//Can fix resizing issue by setting max width and height of components relative to screen size

		var screen = new BorderPane();
		screen.setMaxWidth(programWindow.getWidth());
		screen.setMaxHeight(programWindow.getHeight());
		screen.getStyleClass().add("screen");
		root.getChildren().add(screen);

		var title = new Label("Campaign Overview");
		title.getStyleClass().add("title");

		returnButton = new Button("X");
		returnButton.getStyleClass().add("button");

		Image image = new Image("/Images/setting.png");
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

		var screenTop = new BorderPane();
		screenTop.setCenter(title);
		screenTop.setRight(hBox);

		ScrollPane scrollPane = createScrollableGrid();

		var toolBar = new HBox();

		//Dropdown menu for period
		Label periodLabel = new Label("Period:");
		var periodDropdown = new ComboBox<>();
		periodDropdown.setValue("All"); // Default selection
		periodDropdown.getItems().addAll("All", "Years", "Months", "Weeks", "Days");

		campaigns = controller.getCampaigns();
		campaignDropdown = new ComboBox<>();
		campaignDropdown.getItems().addAll(campaigns.keySet());
		campaignDropdown.setValue("Select Campaign");

		Rectangle refreshButton = new Rectangle(40, 40);
		refreshButton.setOnMouseClicked(e -> {if (campaignDropdown.getValue().equals("Select Campaign")) {new Alert(Alert.AlertType.ERROR, "Please select a campaign").showAndWait();} else {updateCampaigns();}});

		HBox dropdownContainer = new HBox(10, refreshButton, campaignDropdown, periodLabel, periodDropdown); // Spacing of 10px
		dropdownContainer.setPadding(new Insets(10));
		toolBar.getChildren().add(dropdownContainer);

		toolBar.setAlignment(Pos.CENTER);

		var mainVBox = new VBox();
		mainVBox.getChildren().addAll(screenTop, toolBar, scrollPane);

		screen.setCenter(mainVBox);

		//----- SideBar ------------------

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

		saveButton = new Button("Save");
		saveButton.getStyleClass().add("button");

		importButton = new Button("Import");
		importButton.getStyleClass().add("button");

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
		vBox3.getStyleClass().add("screen");

		var filterScroll = new ScrollPane();
		filterScroll.setMinWidth(programWindow.getWidth()/3.2);
		filterScroll.setContent(vBox3);

		screen.setLeft(filterScroll);

		String savedConfig = dashboardController.loadFilterConfiguration();
		if(savedConfig != null) {
			applySavedConfig(savedConfig);
			updateMetrics();
		}

		//--------------------------------

		initialise();
	}

	@Override
	public void initialise() {
		logger.info("Initialising " + this.getClass().getName());
		updateMetrics();
		returnButton.setOnAction(event -> {
			programWindow.startScene(admin);
			SessionHandler.endSession();
		});

		settingsButton.setOnAction(event -> programWindow.settingsScene(session, bounce));

		campaignDropdown.valueProperty().addListener((observable) -> {
			updateMetrics();
			logger.info("metrics have been updated");
		});

		saveButton.setOnAction(event -> {
			String startDateText = startDate != null && startDate.getValue() != null ? startDate.getValue().toString() : "n/a";
			String endDateText = endDate != null && endDate.getValue() != null ? endDate.getValue().toString() : "n/a";
			String selectedGender = getSelectedItems(genderCheckBoxes);
			String selectedAge = getSelectedItems(ageCheckBoxes);
			String selectedIncome = getSelectedItems(incomeCheckBoxes);
			String selectedContext = getSelectedItems(contextCheckBoxes);

			String config = "Gender: "       + selectedGender +
					", Age: "        + selectedAge +
					", Income: "     + selectedIncome +
					", Context: "    + selectedContext +
					", Start Date: " + startDateText +
					", End Date: "   + endDateText;

			int userId = SessionHandler.getSession().getUserId();
			boolean saved = dashboardController.saveFilterConfiguration(userId, config);
			if (saved) {
				logger.info("Filter configuration has been saved Successfully");
			} else {
				logger.warn("Failed to save filter configuration");
			}
		});

		applyFiltersButton.setOnAction(event -> {
			if(campaignDropdown.getValue().equals("Select Campaign")) {
				new Alert(Alert.AlertType.ERROR, "Please select a campaign to inspect in the drop down box").showAndWait();
				return;
			}
			if(startDate.getValue() != null && endDate.getValue() != null) {
				if(startDate.getValue().isAfter(endDate.getValue())) {
					new Alert(Alert.AlertType.ERROR,"Start date must be before End date").showAndWait();
					return;
				}
			}
			updateMetrics();
			logger.info("metrics have been updated");
		});

		importButton.setOnAction(event -> {
			if(!SessionHandler.getSession().isAdmin()) {
				new Alert(Alert.AlertType.ERROR, "To import you need to be an admin").showAndWait();
				return;
			}
			String existingEmail = dashboardController.getEmail(SessionHandler.getSession().getUserId());
			TextInputDialog emailDialog = new TextInputDialog(existingEmail != null ? existingEmail : "");
			emailDialog.setTitle("Enter Email");
			emailDialog.setHeaderText("Please enter your email address for importing");
			emailDialog.setContentText("Email:");
			Optional<String> result = emailDialog.showAndWait().map(String::trim).filter(s -> !s.isEmpty());

			if (!result.isPresent() || result.get().trim().isEmpty()) {
				new Alert(Alert.AlertType.ERROR, "Email is required in order to import").showAndWait();
				return;
			}
			String email = result.get().trim();
			if (!email.matches("^(?=.{1,64}@)[A-Za-z0-9_-]+(\\.[A-Za-z0-9_-]+)*@" + "[^-][A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*(\\.[A-Za-z]{2,})$")) {
				new Alert(Alert.AlertType.ERROR, "Invalid email format, Please enter a valid email address.").showAndWait();
				return;
			}
			dashboardController.updateUserEmail(SessionHandler.getSession().getUserId(), email);

			TextInputDialog campaignDialog = new TextInputDialog();
			campaignDialog.setTitle("New Campaign");
			campaignDialog.setHeaderText("Enter a name for this campaign");
			Optional<String> campaignOut = campaignDialog.showAndWait().map(String::trim).filter(s -> !s.isEmpty());

			if (campaignOut.isEmpty()) return;
			String campaignName = campaignOut.get();


			FileChooser fileChooser = new FileChooser();
			fileChooser.setTitle("Select 3 CSV files: Impressions, Clicks, Server_logs");
			fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));

			fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
			String osName = System.getProperty("os.name").toLowerCase();
			//root directory logic can be omitted but just a feature
			if (osName.contains("win")) {
				File[] roots = File.listRoots();
				if (roots != null && roots.length > 0) {
					fileChooser.setInitialDirectory(roots[0]);
				}
			} else {
				fileChooser.setInitialDirectory(new File("/"));
			}
			List<File> files = fileChooser.showOpenMultipleDialog(programWindow.getStage());
			if (files == null || files.size() != 3) {
				new Alert(Alert.AlertType.ERROR, "Please select 3 CSV files").showAndWait();
				return;
			}
			Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION, "Would you like to import these 3 files?", ButtonType.OK, ButtonType.CANCEL);
			if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
			int campaignId = dashboardController.addCampaign(campaignName);
			if (campaignId < 0) {
				new Alert(Alert.AlertType.ERROR, "Failed to create campaign.").showAndWait();
				return;
			}

			new Thread(() -> {
				try{
					for (File file : files) {
						String filename = file.getName().toLowerCase();
						if (filename.contains("impression")) {
							dashboardController.parseImpression(file.getAbsolutePath(), campaignId);
						} else if (filename.contains("click")) {
							dashboardController.parseClick(file.getAbsolutePath(), campaignId);
						} else if (filename.contains("server")) {
							dashboardController.parseServer(file.getAbsolutePath(), campaignId);
						} else {
							throw new IllegalArgumentException("Unregonised file: " + filename);
						}
					}
					EmailSender.sendEmailWithTemplate(email, "import", SessionHandler.getSession().getUsername());

					Platform.runLater(() -> {
						new Alert(Alert.AlertType.INFORMATION, "Data has benn successfully imported").showAndWait();
					});
				} catch (Exception e) {
					logger.error("error during import", e.getMessage());
					Platform.runLater(() -> {
						new Alert(Alert.AlertType.ERROR, "Import failed: " + e.getMessage());
					});
				}
			}).start();
		});
	}
}
