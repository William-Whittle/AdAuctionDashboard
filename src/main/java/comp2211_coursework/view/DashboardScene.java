package comp2211_coursework.view;


import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DashboardScene extends BaseScene{

	private static final Logger logger = LogManager.getLogger(DashboardScene.class);

	public DashboardScene(ProgramWindow programWindow) {
		super(programWindow);
		logger.info("Setting up page");
	}

	//make the scrollable grid for the dashboard
	private ScrollPane createScrollableGrid() {
		GridPane grid = new GridPane();
		grid.setPadding(new Insets(10));
		grid.setHgap(10); // Horizontal gap between boxes
		grid.setVgap(10); // Vertical gap between rows

		int numRows = 5; // Example: 5 rows
		int numCols = 3; // Fixed: 3 columns per row

		for (int row = 0; row < numRows; row++) {
			for (int col = 0; col < numCols; col++) {
				VBox box = createBox();
				grid.add(box, col, row);
			}
		}

		ScrollPane scrollPane = new ScrollPane();
		scrollPane.setContent(grid);
		scrollPane.setFitToWidth(true);
		scrollPane.setFitToHeight(true);

		return scrollPane;
	}

	private VBox createBox() {
		VBox box = new VBox();
		box.setPrefSize(200, 100); // Set box size
		box.getStyleClass().add("grid-box"); // Style this later

		Label label = new Label("Test");
		box.getChildren().add(label);

		return box;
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

		var title = new Label("Dashboard");
		title.getStyleClass().add("label");

		var closeButton = new Button("X");
		closeButton.getStyleClass().add("button");

		var screenTop = new BorderPane();
		screenTop.setCenter(title);
		screenTop.setRight(closeButton);

		//Main window stuff goes here
		ScrollPane scrollPane = createScrollableGrid();

		screen.setCenter(scrollPane);
	}

	@Override
	public void initialise() {
		logger.info("Initialising " + this.getClass().getName());
	}
}
