package comp2211_coursework.view;

import comp2211_coursework.CSVExporter;
import java.util.ArrayList;
import java.util.Random;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChartScene extends BaseScene{

  private static final Logger logger = LogManager.getLogger(ChartScene.class);

  private Button settingsButton, returnButton, exportDataButton, exportChartsButton;

  private CSVExporter csvExporter;

  public ChartScene(ProgramWindow programWindow){
    super(programWindow);
    logger.info("Setting up scene");
  }

  public void build() {
    logger.info("Building " + this.getClass().getName());

    root = new StackPane();

    var screen = new BorderPane();
    screen.setMaxWidth(640);
    screen.setMaxHeight(480);
    screen.getStyleClass().add("screen");
    root.getChildren().add(screen);

    var title = new Label("Charts");
    title.getStyleClass().add("label");

    settingsButton = new Button("*");
    settingsButton.getStyleClass().add("button");

    returnButton = new Button("X");
    returnButton.getStyleClass().add("button");

    var hBox = new HBox(10);
    hBox.getChildren().addAll(settingsButton, returnButton);

    var screenTop = new BorderPane();
    screenTop.setCenter(title);
    screenTop.setRight(hBox);

    /*


    ------------ Add Images For Charts Here ------------------


     */

    exportChartsButton = new Button("Export CHarts");
    exportChartsButton.getStyleClass().add("button");

    exportDataButton = new Button("Export Data");
    exportDataButton.getStyleClass().add("button");

    var hBox1 = new HBox(10);
    hBox1.setAlignment(Pos.CENTER);
    hBox1.getChildren().addAll(exportChartsButton, exportDataButton);

    screen.setTop(screenTop);
    screen.setBottom(hBox1);

    initialiseButtonListeners();
  }

  public void initialise() {
    logger.info("Initialising " + this.getClass().getName());
    // Initialise all listeners here

    ArrayList<ArrayList<Integer>> data = new ArrayList<>();
    ArrayList<Integer> data1;
    Random random = new Random();

    for (int i = 0; i < 7; i++){
      data1 = new ArrayList<>();
      for (int j = 0; j < 100; j++){
        data1.add(random.nextInt(100, 10000));
      }
      data.add(data1);
    }

    csvExporter = new CSVExporter("default.txt", data);
    csvExporter.exportFile();
  }

  public void initialiseButtonListeners(){
    returnButton.setOnAction(event -> programWindow.dashboardScene());
    settingsButton.setOnAction(event -> programWindow.settingsScene());
    exportChartsButton.setOnAction(new EventHandler<ActionEvent>() {
      @Override
      public void handle(ActionEvent event) {

      }
    });
    exportDataButton.setOnAction(event -> csvExporter.exportFile());
  }
}
