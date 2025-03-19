package comp2211_coursework.view;

import comp2211_coursework.LoginController;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LogInScene extends BaseScene{

  private static final Logger logger = LogManager.getLogger(LogInScene.class);

  private final LoginController loginController;

  private TextField usernameField, passwordField;

  private Button checkCredentialsButton, returnButton;

  public LogInScene(ProgramWindow programWindow){
    super(programWindow);
    logger.info("Setting up scene");
    this.loginController = new LoginController();
  }

  public void build() {
    logger.info("Building " + this.getClass().getName());

    root = new ScalarPane(programWindow.getWidth(), programWindow.getHeight());

    var screen = new BorderPane();
    screen.setMaxWidth(programWindow.getWidth());
    screen.setMaxHeight(programWindow.getHeight());
    screen.getStyleClass().add("screen");
    root.getChildren().add(screen);

    var title = new Label("Log In");
    title.getStyleClass().add("label");

    returnButton = new Button("X");
    returnButton.getStyleClass().add("button");

    var screenTop = new BorderPane();
    screenTop.setCenter(title);
    screenTop.setRight(returnButton);

    var label1 = new Label("Username: ");
    label1.getStyleClass().add("label");

    var label2 = new Label("Password: ");
    label2.getStyleClass().add("label");

    usernameField = new TextField();
    usernameField.setPromptText("Enter Username");
    usernameField.getStyleClass().add("text-field");

    passwordField = new TextField();
    passwordField.setPromptText("Enter Password");
    passwordField.getStyleClass().add("text-field");

    var vBox = new VBox(40);
    vBox.setAlignment(Pos.CENTER);
    vBox.getChildren().addAll(label1, usernameField, label2, passwordField);

    checkCredentialsButton = new Button("Check Credentials");
    checkCredentialsButton.getStyleClass().add("button");

    var screenBottom = new BorderPane();
    screenBottom.setCenter(checkCredentialsButton);

    screen.setTop(screenTop);
    screen.setCenter(vBox);
    screen.setBottom(screenBottom);

    initialise();
  }

  public void initialise() {
    logger.info("Initialising " + this.getClass().getName());
    returnButton.setOnAction(event -> programWindow.startScene());
    checkCredentialsButton.setOnAction(event -> {
      if (this.loginController.validateUser(usernameField.getText(), passwordField.getText())) {
        programWindow.dashboardScene();
      }
      // Show username or password incorrect message
      usernameField.clear();
      passwordField.clear();
    });
  }

}
