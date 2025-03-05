package comp2211_coursework.view;

import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SignUpScene extends BaseScene{

  private static final Logger logger = LogManager.getLogger(SignUpScene.class);

  public SignUpScene(ProgramWindow programWindow){
    super(programWindow);
    logger.info("Setting up scene");
  }

  public void build() {
    logger.info("Building " + this.getClass().getName());

    root = new StackPane();

    var screen = new BorderPane();
    screen.setMaxWidth(640);
    screen.setMaxHeight(480);
    screen.getStyleClass().add("start-screen");
    root.getChildren().add(screen);

    var title = new Label("Sign Up Scene");
    title.getStyleClass().add("label");

    screen.setCenter(title);
  }

  public void initialise() {
    logger.info("Initialising " + this.getClass().getName());
    // Initialise all listeners here
  }
}
