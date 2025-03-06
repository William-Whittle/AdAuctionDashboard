package comp2211_coursework.view;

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
  }

  public void initialiseButtonListeners(){
    returnButton.setOnAction(event -> programWindow.startScene());
    settingsButton.setOnAction(new EventHandler<ActionEvent>() {
      @Override
      public void handle(ActionEvent event) {

      }
    });
    exportChartsButton.setOnAction(new EventHandler<ActionEvent>() {
      @Override
      public void handle(ActionEvent event) {

      }
    });
    exportDataButton.setOnAction(new EventHandler<ActionEvent>() {
      @Override
      public void handle(ActionEvent event) {

      }
    });
  }
}
